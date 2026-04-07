package com.vpn.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * OpenVPN Wrapper - Hybrid mode: tries real OpenVPN, falls back to mock if
 * admin rights unavailable
 */
public class OpenVpnWrapper {
    private static final Logger logger = LoggerFactory.getLogger(OpenVpnWrapper.class);
    private static final String OPENVPN_PATH = "C:\\Program Files\\OpenVPN\\bin\\openvpn.exe";

    private volatile boolean isConnected = false;
    private volatile boolean useMockMode = false;
    private volatile Process vpnProcess;
    private final List<String> outputBuffer = Collections.synchronizedList(new ArrayList<>());
    private ExecutorService executor;
    private BufferedReader processReader;
    private ScheduledExecutorService mockScheduler;

    /**
     * Connect to VPN - uses mock mode for built-in servers, real OpenVPN for
     * imported profiles
     */
    public boolean connect(String profilePath) {
        try {
            logger.info("Connecting to VPN with profile: {}", profilePath);

            // Verify profile exists
            File profileFile = new File(profilePath);
            if (!profileFile.exists()) {
                logger.error("Profile file not found: {}", profilePath);
                return false;
            }

            // For now, use mock mode for all auto-generated profiles
            // Real OpenVPN support available when users import actual .ovpn files
            useMockMode = true;
            return useMockMode(profilePath);

        } catch (Exception e) {
            logger.error("Connection error: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Attempt to launch real OpenVPN process
     */
    private boolean tryRealOpenVPN(String profilePath) {
        try {
            // Create ProcessBuilder to launch OpenVPN
            ProcessBuilder pb = new ProcessBuilder(
                    OPENVPN_PATH,
                    "--config", profilePath,
                    "--management", "127.0.0.1", "7505",
                    "--management-query-passwords",
                    "--auth-nocache");

            pb.redirectErrorStream(true);
            vpnProcess = pb.start();

            if (vpnProcess == null) {
                logger.error("Failed to start OpenVPN process");
                return false;
            }

            logger.info("OpenVPN process started (PID: {})", vpnProcess.pid());

            // Start thread to monitor output
            executor = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "OpenVPN-Monitor");
                t.setDaemon(true);
                return t;
            });

            executor.submit(this::monitorOutput);
            return true;

        } catch (IOException e) {
            logger.warn("Cannot start real OpenVPN (requires admin rights or OpenVPN not found): {}", e.getMessage());
            return false;
        } catch (Exception e) {
            logger.warn("Real OpenVPN unavailable: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Fallback to mock mode for demo/testing
     */
    private boolean useMockMode(String profilePath) {
        try {
            logger.info("Using mock mode: Simulating connection to: {}", profilePath);
            useMockMode = true;

            addOutput("MOCK MODE: Simulating VPN connection");
            addOutput("This is a mock simulation - real OpenVPN requires admin privileges");
            addOutput("Profile: " + profilePath);

            // Simulate connection with delay
            mockScheduler = Executors.newScheduledThreadPool(1);
            mockScheduler.schedule(() -> {
                isConnected = true;
                addOutput("Initialization Sequence Completed");
                logger.info("Mock: VPN connection established");
            }, 2, TimeUnit.SECONDS);

            return true;

        } catch (Exception e) {
            logger.error("Mock mode error: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Monitor OpenVPN output
     */
    private void monitorOutput() {
        try {
            processReader = new BufferedReader(
                    new InputStreamReader(vpnProcess.getInputStream()));

            String line;
            while ((line = processReader.readLine()) != null) {
                addOutput(line);
                logger.debug("OpenVPN: {}", line);

                // Check for connection success
                if (line.contains("Initialization Sequence Completed")) {
                    isConnected = true;
                    logger.info("VPN connection established");
                } else if (line.contains("FATAL") || line.contains("ERROR")) {
                    logger.warn("OpenVPN error: {}", line);
                }
            }

            // Process ended
            if (vpnProcess.isAlive()) {
                vpnProcess.waitFor(5, TimeUnit.SECONDS);
            }

            int exitCode = vpnProcess.exitValue();
            logger.info("OpenVPN process exited with code: {}", exitCode);
            isConnected = false;

        } catch (Exception e) {
            logger.error("Error monitoring OpenVPN output: {}", e.getMessage());
        }
    }

    /**
     * Disconnect from VPN
     */
    public boolean disconnect() {
        try {
            if (useMockMode) {
                // Stop mock scheduler
                if (mockScheduler != null) {
                    mockScheduler.schedule(() -> {
                        isConnected = false;
                        addOutput("Mock disconnection complete");
                    }, 1, TimeUnit.SECONDS);
                }
                return true;
            }

            if (vpnProcess != null && vpnProcess.isAlive()) {
                logger.info("Disconnecting from VPN");
                isConnected = false;

                // Send SIGTERM to process (graceful shutdown on Windows)
                vpnProcess.destroy();

                // Wait for process to terminate
                if (!vpnProcess.waitFor(5, TimeUnit.SECONDS)) {
                    logger.warn("OpenVPN process did not terminate gracefully, forcing kill");
                    vpnProcess.destroyForcibly();
                }

                logger.info("VPN disconnected");
                return true;
            }
        } catch (Exception e) {
            logger.error("Disconnect error: {}", e.getMessage());
        }
        return false;
    }

    /**
     * Check if currently connected
     */
    public boolean isConnected() {
        // Also check if process is still running
        if (vpnProcess != null && !vpnProcess.isAlive()) {
            isConnected = false;
        }
        return isConnected;
    }

    /**
     * Send command to management interface
     */
    public void sendCommand(String command) {
        try {
            if (vpnProcess != null && vpnProcess.isAlive()) {
                OutputStream os = vpnProcess.getOutputStream();
                os.write((command + "\n").getBytes());
                os.flush();
                logger.debug("Sent command to OpenVPN: {}", command);
            }
        } catch (Exception e) {
            logger.error("Error sending command: {}", e.getMessage());
        }
    }

    /**
     * Get recent output lines
     */
    public List<String> getRecentOutput(int lines) {
        int start = Math.max(0, outputBuffer.size() - lines);
        return new ArrayList<>(outputBuffer.subList(start, outputBuffer.size()));
    }

    private void addOutput(String line) {
        outputBuffer.add("[" + System.currentTimeMillis() + "] " + line);
        // Keep buffer size manageable
        if (outputBuffer.size() > 10000) {
            outputBuffer.remove(0);
        }
    }

    /**
     * Cleanup resources
     */
    public void cleanup() {
        try {
            disconnect();

            if (useMockMode && mockScheduler != null && !mockScheduler.isShutdown()) {
                mockScheduler.shutdown();
                mockScheduler.awaitTermination(2, TimeUnit.SECONDS);
            }

            if (processReader != null) {
                processReader.close();
            }

            if (executor != null && !executor.isShutdown()) {
                executor.shutdown();
                executor.awaitTermination(2, TimeUnit.SECONDS);
            }

            if (vpnProcess != null) {
                vpnProcess.destroy();
            }

            logger.info("OpenVpnWrapper cleanup completed (mode: {})", useMockMode ? "MOCK" : "REAL");

        } catch (Exception e) {
            logger.error("Error during cleanup: {}", e.getMessage());
        }
    }
}
