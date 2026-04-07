package com.vpn.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.InetAddress;
import java.net.Socket;
import java.util.concurrent.*;

/**
 * Network utility service for ping and IP checks
 */
public class NetworkService {
    private static final Logger logger = LoggerFactory.getLogger(NetworkService.class);
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    /**
     * Ping a host and return latency in ms
     */
    public long ping(String host, int timeout) {
        try {
            long startTime = System.currentTimeMillis();
            InetAddress address = InetAddress.getByName(host);
            boolean reachable = address.isReachable(timeout);
            long endTime = System.currentTimeMillis();

            if (reachable) {
                long latency = endTime - startTime;
                logger.debug("Ping to {}: {} ms", host, latency);
                return latency;
            } else {
                logger.warn("Host {} not reachable", host);
                return -1;
            }
        } catch (Exception e) {
            logger.error("Ping failed for {}: {}", host, e.getMessage());
            return -1;
        }
    }

    /**
     * Get public IPv4 address (mock)
     */
    public String getPublicIpv4() {
        try {
            // Mock: simulate getting IPv4
            Thread.sleep(500);
            String[] mockIps = {
                    "90.184.224.59",
                    "203.0.113.45",
                    "198.51.100.123",
                    "192.0.2.78"
            };
            return mockIps[(int) (Math.random() * mockIps.length)];
        } catch (Exception e) {
            logger.error("Failed to get IPv4: {}", e.getMessage());
            return "Unknown";
        }
    }

    /**
     * Get public IPv6 address (mock)
     */
    public String getPublicIpv6() {
        try {
            // Mock: simulate getting IPv6
            Thread.sleep(500);
            String[] mockIps = {
                    "2a05:f6c4:4c85:0:203b:114a:79b4:eb58",
                    "2001:db8::1",
                    "2001:4860:4860::8888",
                    "2606:4700:4700::1111"
            };
            return mockIps[(int) (Math.random() * mockIps.length)];
        } catch (Exception e) {
            logger.error("Failed to get IPv6: {}", e.getMessage());
            return "Unknown";
        }
    }

    /**
     * Get public IPs asynchronously
     */
    public void getPublicIpsAsync(IpCallback callback) {
        executor.submit(() -> {
            String ipv4 = getPublicIpv4();
            String ipv6 = getPublicIpv6();
            callback.onIpsRetrieved(ipv4, ipv6);
        });
    }

    /**
     * Check internet connectivity
     */
    public boolean isInternetConnected() {
        return ping("8.8.8.8", 3000) > 0 || ping("1.1.1.1", 3000) > 0;
    }

    /**
     * Callback interface for IP retrieval
     */
    public interface IpCallback {
        void onIpsRetrieved(String ipv4, String ipv6);
    }

    /**
     * Shutdown executor
     */
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
