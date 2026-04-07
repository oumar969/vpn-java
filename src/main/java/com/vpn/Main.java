package com.vpn;

import javafx.application.Application;
import javafx.stage.Stage;
import com.vpn.ui.MainWindow;

/**
 * VPN Client Application Entry Point
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        MainWindow mainWindow = new MainWindow(primaryStage);
        mainWindow.show();
    }

    @Override
    public void stop() throws Exception {
        // Cleanup on app exit
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
