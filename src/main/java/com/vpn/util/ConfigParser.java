package com.vpn.util;

import java.io.File;

/**
 * Utility for parsing .ovpn configuration files
 */
public class ConfigParser {

    /**
     * Parse .ovpn file for key settings
     */
    public static OvpnConfig parseOvpnFile(String filePath) throws Exception {
        OvpnConfig config = new OvpnConfig();

        java.nio.file.Files.lines(new File(filePath).toPath())
                .filter(line -> !line.trim().startsWith("#") && !line.trim().isEmpty())
                .forEach(line -> {
                    String trimmed = line.trim();

                    if (trimmed.startsWith("remote ")) {
                        String[] parts = trimmed.split("\\s+");
                        if (parts.length >= 2) {
                            config.setRemoteHost(parts[1]);
                        }
                        if (parts.length >= 3) {
                            config.setRemotePort(Integer.parseInt(parts[2]));
                        }
                    }

                    if (trimmed.startsWith("proto ")) {
                        String[] parts = trimmed.split("\\s+");
                        if (parts.length >= 2) {
                            config.setProtocol(parts[1]);
                        }
                    }

                    if (trimmed.startsWith("cipher ")) {
                        String[] parts = trimmed.split("\\s+");
                        if (parts.length >= 2) {
                            config.setCipher(parts[1]);
                        }
                    }

                    if (trimmed.startsWith("auth ")) {
                        String[] parts = trimmed.split("\\s+");
                        if (parts.length >= 2) {
                            config.setAuth(parts[1]);
                        }
                    }

                    if (trimmed.contains("comp-lzo")) {
                        config.setCompression(true);
                    }
                });

        return config;
    }

    /**
     * Inner class for storing parsed OVPN configuration
     */
    public static class OvpnConfig {
        private String remoteHost;
        private int remotePort = 1194;
        private String protocol = "UDP";
        private String cipher = "AES-256-CBC";
        private String auth = "SHA256";
        private boolean compression = false;

        // Getters and setters
        public String getRemoteHost() {
            return remoteHost;
        }

        public void setRemoteHost(String remoteHost) {
            this.remoteHost = remoteHost;
        }

        public int getRemotePort() {
            return remotePort;
        }

        public void setRemotePort(int remotePort) {
            this.remotePort = remotePort;
        }

        public String getProtocol() {
            return protocol;
        }

        public void setProtocol(String protocol) {
            this.protocol = protocol;
        }

        public String getCipher() {
            return cipher;
        }

        public void setCipher(String cipher) {
            this.cipher = cipher;
        }

        public String getAuth() {
            return auth;
        }

        public void setAuth(String auth) {
            this.auth = auth;
        }

        public boolean isCompression() {
            return compression;
        }

        public void setCompression(boolean compression) {
            this.compression = compression;
        }

        @Override
        public String toString() {
            return String.format("OvpnConfig{host=%s, port=%d, proto=%s, cipher=%s, auth=%s}",
                    remoteHost, remotePort, protocol, cipher, auth);
        }
    }
}
