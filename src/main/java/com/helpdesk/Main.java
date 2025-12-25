package com.helpdesk;

import com.helpdesk.database.DatabaseInitializer;
import com.helpdesk.ui.LoginFrame;
import javafx.application.Application;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;

public class Main extends Application {
    
    static {
        // Suppress all JavaFX warnings - executed before main() runs
        disableLogging();
    }
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialize database
            DatabaseInitializer.initialize();
            
            primaryStage.setTitle("Helpdesk Management System");
            LoginFrame loginFrame = new LoginFrame(primaryStage);
            loginFrame.show();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void stop() {
        // Cleanup resources
        System.out.println("Application closing...");
    }
    
    public static void main(String[] args) {
        launch(args);
    }
    
    /**
     * Completely disable JavaFX CSS warnings and other debug logging
     */
    private static void disableLogging() {
        try {
            // Disable all logging
            LogManager.getLogManager().reset();
            
            // Set root logger to OFF
            Logger rootLogger = Logger.getLogger("");
            rootLogger.setLevel(Level.OFF);
            
            // Disable all handlers
            for (Handler handler : Logger.getLogger("").getHandlers()) {
                handler.setLevel(Level.OFF);
            }
            
            // Specifically disable JavaFX loggers
            disableLogger("javafx");
            disableLogger("javafx.scene");
            disableLogger("javafx.scene.CssStyleHelper");
            disableLogger("javafx.scene.control");
            disableLogger("javafx.graphics");
            disableLogger("javafx.fxml");
            disableLogger("com.sun.javafx");
            
        } catch (Exception e) {
            // If there's an error, just continue - it's not critical
        }
    }
    
    /**
     * Helper method to disable a specific logger
     */
    private static void disableLogger(String name) {
        Logger logger = Logger.getLogger(name);
        logger.setLevel(Level.OFF);
        logger.setUseParentHandlers(false);
        
        // Remove all handlers
        for (Handler handler : logger.getHandlers()) {
            logger.removeHandler(handler);
        }
    }
}