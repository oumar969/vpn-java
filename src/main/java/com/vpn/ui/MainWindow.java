package com.vpn.ui;

import com.vpn.model.ConnectionLog;
import com.vpn.model.ConnectionProfile;
import com.vpn.model.ConnectionState;
import com.vpn.model.VPNServer;
import com.vpn.service.VpnService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;

/**
 * Main application window with JavaFX UI
 */
public class MainWindow implements VpnService.VpnServiceListener {
    private static final Logger logger = LoggerFactory.getLogger(MainWindow.class);

    private Stage primaryStage;
    private VpnService vpnService;

    // UI Components
    private BorderPane root;
    private ComboBox<VPNServer> serverCombo;
    private Button connectButton;
    private Button disconnectButton;
    private Label statusLabel;
    private Label ipLabel;
    private Label ipv4Label;
    private Label ipv6Label;
    private ListView<ConnectionLog> historyListView;
    private TextArea logArea;
    private Label currentPingLabel;

    public MainWindow(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.vpnService = new VpnService();
        this.vpnService.addListener(this);

        // Set IP update callback
        this.vpnService.setIpUpdateCallback((ipv4, ipv6) -> {
            Platform.runLater(() -> {
                ipv4Label.setText(ipv4);
                ipv6Label.setText(ipv6);
            });
        });

        initializeUI();
    }

    private void initializeUI() {
        root = new BorderPane();
        root.setPadding(new Insets(10));

        // Top: Connection controls
        root.setTop(createTopPanel());

        // Center: Server list and connection info
        HBox centerBox = new HBox(10);
        centerBox.setPadding(new Insets(10));
        centerBox.getChildren().addAll(
                createServerPanel(),
                createInfoPanel());
        HBox.setHgrow(createServerPanel(), Priority.ALWAYS);
        HBox.setHgrow(createInfoPanel(), Priority.ALWAYS);
        root.setCenter(centerBox);

        // Bottom: Logs and history
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab historyTab = new Tab("Connection History", createHistoryPanel());
        Tab logsTab = new Tab("Logs", createLogsPanel());

        tabPane.getTabs().addAll(historyTab, logsTab);
        root.setBottom(tabPane);

        Scene scene = new Scene(root, 1000, 800);
        primaryStage.setScene(scene);
        primaryStage.setTitle("VPN Client");
        primaryStage.setOnCloseRequest(e -> {
            vpnService.shutdown();
        });
    }

    private VBox createTopPanel() {
        VBox topPanel = new VBox(10);
        topPanel.setStyle("-fx-border-color: #cccccc; -fx-border-width: 0 0 1 0;");
        topPanel.setPadding(new Insets(10));

        // Status
        HBox statusBox = new HBox(10);
        Label statusText = new Label("Status:");
        statusLabel = new Label("Disconnected");
        statusLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #ff0000;");
        statusBox.getChildren().addAll(statusText, statusLabel);

        // IP Info
        HBox ipBox = new HBox(20);
        Label ipv4Text = new Label("IPv4:");
        ipv4Label = new Label("Checking...");
        ipv4Label.setStyle("-fx-font-weight: bold;");

        Label ipv6Text = new Label("IPv6:");
        ipv6Label = new Label("Checking...");
        ipv6Label.setStyle("-fx-font-weight: bold;");

        ipBox.getChildren().addAll(ipv4Text, ipv4Label, ipv6Text, ipv6Label);

        topPanel.getChildren().addAll(statusBox, ipBox);
        return topPanel;
    }

    private VBox createServerPanel() {
        VBox panel = new VBox(10);
        panel.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1;");
        panel.setPadding(new Insets(10));

        Label title = new Label("VPN Servers");
        title.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        // Server dropdown
        serverCombo = new ComboBox<>();
        serverCombo.setPrefWidth(200);
        loadMockServers();

        // Ping label
        currentPingLabel = new Label("Ping: --");

        // Connection buttons
        connectButton = new Button("Connect");
        connectButton.setPrefWidth(100);
        connectButton.setOnAction(e -> connect());

        disconnectButton = new Button("Disconnect");
        disconnectButton.setPrefWidth(100);
        disconnectButton.setDisable(true);
        disconnectButton.setOnAction(e -> disconnect());

        Button importButton = new Button("Import Profile");
        importButton.setOnAction(e -> importProfile());

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(connectButton, disconnectButton, importButton);

        HBox pingCheckBox = new HBox(10);
        Button checkPingButton = new Button("Check Ping");
        checkPingButton.setOnAction(e -> checkSelectedServerPing());
        pingCheckBox.getChildren().addAll(checkPingButton, currentPingLabel);

        panel.getChildren().addAll(
                title,
                serverCombo,
                pingCheckBox,
                buttonBox);

        return panel;
    }

    private VBox createInfoPanel() {
        VBox panel = new VBox(10);
        panel.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1;");
        panel.setPadding(new Insets(10));

        Label title = new Label("Connection Info");
        title.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        TextArea infoArea = new TextArea();
        infoArea.setEditable(false);
        infoArea.setPrefRowCount(15);
        infoArea.setText("No connection info available");

        panel.getChildren().addAll(title, infoArea);
        VBox.setVgrow(infoArea, Priority.ALWAYS);
        return panel;
    }

    private VBox createHistoryPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));

        Label title = new Label("Connection History");
        title.setStyle("-fx-font-size: 12; -fx-font-weight: bold;");

        historyListView = new ListView<>();
        historyListView.setPrefHeight(150);

        Button clearButton = new Button("Clear History");
        clearButton.setOnAction(e -> vpnService.getConnectionHistory().clear());

        panel.getChildren().addAll(title, historyListView, clearButton);
        VBox.setVgrow(historyListView, Priority.ALWAYS);
        return panel;
    }

    private VBox createLogsPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));

        Label title = new Label("Application Logs");
        title.setStyle("-fx-font-size: 12; -fx-font-weight: bold;");

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setWrapText(false);
        logArea.setPrefHeight(150);

        Button clearLogsButton = new Button("Clear Logs");
        clearLogsButton.setOnAction(e -> logArea.clear());

        panel.getChildren().addAll(title, logArea, clearLogsButton);
        VBox.setVgrow(logArea, Priority.ALWAYS);
        return panel;
    }

    private void loadMockServers() {
        VPNServer[] mockServers = {
                new VPNServer("DK - Copenhagen", "Denmark", "dk-cph.example.com", 1194, "UDP"),
                new VPNServer("US - New York", "United States", "us-ny.example.com", 1194, "UDP"),
                new VPNServer("US - Los Angeles", "United States", "us-la.example.com", 1194, "UDP"),
                new VPNServer("EU - Germany", "Germany", "eu-de.example.com", 1194, "UDP"),
                new VPNServer("EU - UK", "United Kingdom", "eu-uk.example.com", 1194, "TCP"),
                new VPNServer("Asia - Singapore", "Singapore", "asia-sg.example.com", 1194, "UDP"),
                new VPNServer("Asia - Japan", "Japan", "asia-jp.example.com", 1194, "TCP"),
        };

        serverCombo.getItems().addAll(mockServers);
        serverCombo.getSelectionModel().selectFirst();
    }

    private void connect() {
        VPNServer selected = serverCombo.getValue();
        if (selected == null) {
            showAlert("Error", "Please select a server");
            return;
        }

        logger.info("Connecting to: {} ({})", selected.getName(), selected.getAddress());
        connectButton.setDisable(true);
        serverCombo.setDisable(true);

        // Clear IP labels
        ipv4Label.setText("Connecting...");
        ipv6Label.setText("Connecting...");

        new Thread(() -> {
            boolean success = vpnService.connect(selected);
            Platform.runLater(() -> {
                if (!success) {
                    connectButton.setDisable(false);
                    serverCombo.setDisable(false);
                }
            });
        }).start();
    }

    private void disconnect() {
        disconnectButton.setDisable(true);
        new Thread(() -> {
            vpnService.disconnect();
            Platform.runLater(() -> {
                disconnectButton.setDisable(false);
                ipv4Label.setText("--");
                ipv6Label.setText("--");
            });
        }).start();
    }

    private void checkSelectedServerPing() {
        VPNServer server = serverCombo.getValue();
        if (server != null) {
            new Thread(() -> {
                vpnService.checkServerPing(server);
            }).start();
        }
    }

    private void importProfile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import OpenVPN Profile");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("OpenVPN Profiles (*.ovpn)", "*.ovpn"),
                new FileChooser.ExtensionFilter("All Files", "*.*"));

        File selectedFile = fileChooser.showOpenDialog(primaryStage);

        if (selectedFile != null) {
            try {
                // Create profiles directory if it doesn't exist
                File profilesDir = new File(System.getProperty("user.home"), ".vpn-client/profiles");
                if (!profilesDir.exists()) {
                    profilesDir.mkdirs();
                }

                // Copy file to profiles directory
                File destFile = new File(profilesDir, "imported-" + selectedFile.getName());
                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                showAlert("Success",
                        "Profile imported: " + selectedFile.getName() + "\n\nYou can now use this profile to connect!");

                logger.info("Profile imported: {} -> {}", selectedFile.getAbsolutePath(), destFile.getAbsolutePath());

            } catch (Exception e) {
                showAlert("Error", "Failed to import profile: " + e.getMessage());
                logger.error("Profile import failed: {}", e.getMessage(), e);
            }
        }
    }

    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    public void show() {
        primaryStage.show();
    }

    @Override
    public void onStateChanged(ConnectionState newState) {
        Platform.runLater(() -> {
            statusLabel.setText(newState.getDisplayName());

            // Update server display info
            if (vpnService.getCurrentServer() != null) {
                VPNServer current = vpnService.getCurrentServer();
                logArea.appendText("[INFO] Server: " + current.getName() + " (" + current.getCountry() + ")\n");
            }

            switch (newState) {
                case CONNECTED:
                    statusLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #00aa00;");
                    connectButton.setDisable(true);
                    disconnectButton.setDisable(false);
                    logArea.appendText("[SUCCESS] Connection established\n");
                    break;
                case DISCONNECTED:
                    statusLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #ff0000;");
                    connectButton.setDisable(false);
                    disconnectButton.setDisable(true);
                    serverCombo.setDisable(false);
                    logArea.appendText("[INFO] Disconnected\n");
                    break;
                case CONNECTING:
                case DISCONNECTING:
                    statusLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #ffaa00;");
                    connectButton.setDisable(true);
                    disconnectButton.setDisable(true);
                    break;
                case ERROR:
                    statusLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #ff0000;");
                    connectButton.setDisable(false);
                    disconnectButton.setDisable(true);
                    serverCombo.setDisable(false);
                    logArea.appendText("[ERROR] Connection failed\n");
                    break;
            }
        });
    }

    @Override
    public void onServerChanged(VPNServer server) {
        Platform.runLater(() -> {
            if (server.getPing() != -1) {
                currentPingLabel.setText("Ping: " + server.getPing() + "ms");
            }
        });
    }

    @Override
    public void onError(String errorMessage) {
        Platform.runLater(() -> {
            logArea.appendText("[ERROR] " + errorMessage + "\n");
            showAlert("Error", errorMessage);
        });
    }

    @Override
    public void onStatusUpdated(String status) {
        Platform.runLater(() -> {
            logArea.appendText("[INFO] " + status + "\n");

            // Parse and display IP addresses if present
            if (status.contains("IPv4:")) {
                logArea.appendText(status + "\n");
            }
            if (status.contains("IPv6:")) {
                logArea.appendText(status + "\n");
            }
        });
    }
}
