package com.vpn.util;

/**
 * Constants used throughout the application
 */
public class AppConstants {

    // OpenVPN paths
    public static final String OPENVPN_PATH_WINDOWS = "C:\\Program Files\\OpenVPN\\bin\\openvpn.exe";
    public static final String OPENVPN_PATH_LINUX = "/usr/bin/openvpn";
    public static final String OPENVPN_PATH_MAC = "/usr/local/bin/openvpn";

    // Directory paths
    public static final String PROFILES_DIR = System.getProperty("user.home") + "/.vpn-java/profiles";
    public static final String CONFIG_DIR = System.getProperty("user.home") + "/.vpn-java/config";
    public static final String LOGS_DIR = System.getProperty("user.home") + "/.vpn-java/logs";

    // Connection settings
    public static final int DEFAULT_OPENVPN_PORT = 1194;
    public static final int PING_TIMEOUT = 5000; // ms
    public static final int CONNECTION_TIMEOUT = 10000; // ms
    public static final int MAX_RECONNECT_ATTEMPTS = 5;
    public static final int RECONNECT_DELAY = 2000; // ms

    // UI
    public static final String APP_TITLE = "VPN Client";
    public static final String APP_VERSION = "1.0.0";
    public static final int WINDOW_WIDTH = 1000;
    public static final int WINDOW_HEIGHT = 800;

    // Network
    public static final String PUBLIC_IP_SERVICE_URL = "https://api.ipify.org?format=json";
    public static final String TEST_HOST = "8.8.8.8";
    public static final int TEST_PORT = 53;
}
