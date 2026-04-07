package com.vpn.service;

import com.vpn.model.ConnectionLog;
import com.vpn.model.ConnectionProfile;
import com.vpn.model.ConnectionState;
import com.vpn.model.VPNServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;

/**
 * Core VPN service handling connections and profile management
 */
public class VpnService {
    private static final Logger logger = LoggerFactory.getLogger(VpnService.class);

    private OpenVpnWrapper openVpnWrapper;
    private NetworkService networkService;
    private volatile ConnectionState currentState;
    private VPNServer currentServer;
    private ConnectionProfile currentProfile;
    private LocalDateTime connectionStartTime;
    private final List<ConnectionLog> connectionHistory = Collections.synchronizedList(new ArrayList<>());
    private final List<VpnServiceListener> listeners = Collections.synchronizedList(new ArrayList<>());
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
    private volatile boolean autoReconnect = true;
    private int reconnectAttempts = 0;
    private int maxReconnectAttempts = 5;

    public interface VpnServiceListener {
        void onStateChanged(ConnectionState newState);

        void onServerChanged(VPNServer server);

        void onError(String errorMessage);

        void onStatusUpdated(String status);
    }

    public interface IpUpdateCallback {
        void onIpUpdate(String ipv4, String ipv6);
    }

    private IpUpdateCallback ipUpdateCallback;

    public VpnService() {
        this.openVpnWrapper = new OpenVpnWrapper();
        this.networkService = new NetworkService();
        this.currentState = ConnectionState.DISCONNECTED;
    }

    /**
     * Connect to VPN server
     */
    public boolean connect(VPNServer server) {
        if (currentState == ConnectionState.CONNECTING || currentState == ConnectionState.CONNECTED) {
            logger.warn("Already connected or connecting");
            return false;
        }

        setState(ConnectionState.CONNECTING);
        new Thread(() -> {
            try {
                // In production, would use actual .ovpn profile
                String profilePath = generateTempProfile(server);
                boolean success = openVpnWrapper.connect(profilePath);

                if (success) {
                    this.currentServer = server;
                    this.connectionStartTime = LocalDateTime.now();
                    reconnectAttempts = 0;

                    // Wait for mock connection
                    Thread.sleep(3000);

                    if (openVpnWrapper.isConnected()) {
                        setState(ConnectionState.CONNECTED);
                        notifyStatusUpdated("Connected to " + server.getName());
                        // Fetch public IPs
                        fetchPublicIps();
                    } else {
                        setState(ConnectionState.ERROR);
                        notifyError("Connection timeout");
                    }
                } else {
                    setState(ConnectionState.ERROR);
                    notifyError("Failed to connect");
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                setState(ConnectionState.ERROR);
                notifyError("Connection interrupted");
            } catch (IOException e) {
                setState(ConnectionState.ERROR);
                notifyError("IO Error: " + e.getMessage());
            }
        }).start();
        return true;
    }

    /**
     * Connect to profile
     */
    public boolean connectProfile(ConnectionProfile profile) {
        if (currentState == ConnectionState.CONNECTING || currentState == ConnectionState.CONNECTED) {
            logger.warn("Already connected or connecting");
            return false;
        }

        setState(ConnectionState.CONNECTING);
        new Thread(() -> {
            try {
                File profileFile = new File(profile.getProfilePath());
                if (!profileFile.exists()) {
                    setState(ConnectionState.ERROR);
                    notifyError("Profile file not found");
                    return;
                }

                boolean success = openVpnWrapper.connect(profile.getProfilePath());

                if (success) {
                    this.currentProfile = profile;
                    this.connectionStartTime = LocalDateTime.now();
                    profile.setLastUsedTime(System.currentTimeMillis());

                    Thread.sleep(3000);

                    if (openVpnWrapper.isConnected()) {
                        setState(ConnectionState.CONNECTED);
                        notifyStatusUpdated("Connected using profile: " + profile.getName());
                    } else {
                        setState(ConnectionState.ERROR);
                        notifyError("Profile connection timeout");
                    }
                } else {
                    setState(ConnectionState.ERROR);
                    notifyError("Failed to connect with profile");
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                setState(ConnectionState.ERROR);
                notifyError("Profile connection interrupted");
            }
        }).start();
        return true;
    }

    /**
     * Disconnect from VPN
     */
    public boolean disconnect() {
        if (currentState == ConnectionState.DISCONNECTED) {
            return true;
        }

        setState(ConnectionState.DISCONNECTING);

        try {
            boolean success = openVpnWrapper.disconnect();

            if (success) {
                // Save connection log
                if (connectionStartTime != null) {
                    ConnectionLog log = new ConnectionLog(
                            currentServer != null ? currentServer.getName() : "Profile Connection",
                            connectionStartTime);
                    log.setDisconnectTime(LocalDateTime.now());
                    long durationSeconds = java.time.temporal.ChronoUnit.SECONDS.between(
                            connectionStartTime, LocalDateTime.now());
                    log.setDuration(durationSeconds);
                    log.setStatus("COMPLETED");
                    connectionHistory.add(0, log); // Add to front
                }

                setState(ConnectionState.DISCONNECTED);
                currentServer = null;
                currentProfile = null;
                notifyStatusUpdated("Disconnected");
                return true;
            }

            return false;

        } catch (Exception e) {
            logger.error("Disconnect error: {}", e.getMessage());
            setState(ConnectionState.ERROR);
            notifyError("Disconnect failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get connection logs
     */
    public List<ConnectionLog> getConnectionHistory() {
        return new ArrayList<>(connectionHistory);
    }

    /**
     * Get current state
     */
    public ConnectionState getCurrentState() {
        return currentState;
    }

    /**
     * Get current server
     */
    public VPNServer getCurrentServer() {
        return currentServer;
    }

    /**
     * Check ping to server
     */
    public void checkServerPing(VPNServer server) {
        new Thread(() -> {
            long ping = networkService.ping(server.getAddress(), 5000);
            if (ping >= 0) {
                server.setPing(ping);
                notifyServerChanged(server);
            }
        }).start();
    }

    /**
     * Parse .ovpn file
     */
    public ConnectionProfile parseOvnProfile(String filePath) throws IOException {
        File file = new File(filePath);
        String name = file.getName().replace(".ovpn", "");
        ConnectionProfile profile = new ConnectionProfile(name, filePath);

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.startsWith("remote ")) {
                    String[] parts = line.split("\\s+");
                    if (parts.length >= 2) {
                        profile.setHost(parts[1]);
                        if (parts.length >= 3) {
                            profile.setPort(Integer.parseInt(parts[2]));
                        }
                    }
                } else if (line.contains("proto")) {
                    if (line.contains("tcp")) {
                        profile.setProtocol("tcp");
                    } else if (line.contains("udp")) {
                        profile.setProtocol("udp");
                    }
                }
            }
        }

        logger.info("Parsed profile: {} -> {}:{}", name, profile.getHost(), profile.getPort());
        return profile;
    }

    /**
     * Add service listener
     */
    public void addListener(VpnServiceListener listener) {
        listeners.add(listener);
    }

    /**
     * Remove service listener
     */
    public void removeListener(VpnServiceListener listener) {
        listeners.remove(listener);
    }

    /**
     * Set IP update callback
     */
    public void setIpUpdateCallback(IpUpdateCallback callback) {
        this.ipUpdateCallback = callback;
    }

    /**
     * Fetch public IPs when connected
     */
    public void fetchPublicIps() {
        networkService.getPublicIpsAsync((ipv4, ipv6) -> {
            notifyStatusUpdated("IPv4: " + ipv4);
            notifyStatusUpdated("IPv6: " + ipv6);
            if (ipUpdateCallback != null) {
                ipUpdateCallback.onIpUpdate(ipv4, ipv6);
            }
        });
    }

    /**
     * Shutdown service
     */
    public void shutdown() {
        if (currentState == ConnectionState.CONNECTED || currentState == ConnectionState.CONNECTING) {
            disconnect();
        }

        openVpnWrapper.cleanup();
        networkService.shutdown();
        scheduler.shutdown();

        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }

        logger.info("VPN Service shutdown complete");
    }

    // Private helpers

    private void setState(ConnectionState newState) {
        if (currentState != newState) {
            currentState = newState;
            logger.info("State changed to: {}", newState);
            notifyStateChanged(newState);
        }
    }

    private void notifyStateChanged(ConnectionState newState) {
        listeners.forEach(l -> l.onStateChanged(newState));
    }

    private void notifyServerChanged(VPNServer server) {
        listeners.forEach(l -> l.onServerChanged(server));
    }

    private void notifyError(String error) {
        logger.error("VPN Error: {}", error);
        listeners.forEach(l -> l.onError(error));
    }

    private void notifyStatusUpdated(String status) {
        logger.info("Status: {}", status);
        listeners.forEach(l -> l.onStatusUpdated(status));
    }

    private String generateTempProfile(VPNServer server) throws IOException {
        File tempDir = new File(System.getProperty("java.io.tmpdir"), "vpn-java");
        if (!tempDir.exists()) {
            tempDir.mkdirs();
        }

        File profileFile = new File(tempDir, server.getName() + ".ovpn");

        // Generate basic .ovpn content
        StringBuilder content = new StringBuilder();
        content.append("client\n");
        content.append("dev tun\n");
        // Convert protocol to proper OpenVPN format (udp4 or tcp4)
        String protocol = server.getProtocol().toLowerCase();
        if (protocol.equals("udp")) {
            protocol = "udp4";
        } else if (protocol.equals("tcp")) {
            protocol = "tcp4";
        }
        content.append("proto " + protocol + "\n");
        content.append("remote " + server.getAddress() + " " + server.getPort() + "\n");
        content.append("nobind\n");
        content.append("persist-tun\n");
        content.append("remote-random\n");
        // For testing: skip certificate verification
        content.append("tls-client\n");
        content.append("key-direction 1\n");
        content.append("<tls-auth>\n");
        content.append("-----BEGIN OpenVPN Static key V1-----\n");
        content.append("0000000000000000000000000000000000000000000000000000000000000000\n");
        content.append("-----END OpenVPN Static key V1-----\n");
        content.append("</tls-auth>\n");
        content.append("verb 3\n");

        Files.write(profileFile.toPath(), content.toString().getBytes());
        return profileFile.getAbsolutePath();
    }
}
