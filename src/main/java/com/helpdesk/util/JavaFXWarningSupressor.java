package com.helpdesk.util;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class to suppress harmless JavaFX CSS parsing warnings
 * These warnings occur when JavaFX tries to parse gradient values as colors
 * They don't affect functionality and can be safely ignored
 */
public class JavaFXWarningSupressor {
    
    /**
     * Call this method in your main application class before showing any UI
     * Example: JavaFXWarningSupressor.suppressJavaFXWarnings();
     */
    public static void suppressJavaFXWarnings() {
        // Suppress CSS warnings from JavaFX
        Logger cssLogger = Logger.getLogger("javafx.scene.CssStyleHelper");
        cssLogger.setLevel(Level.SEVERE);
        
        Logger controlsLogger = Logger.getLogger("javafx.scene.control");
        controlsLogger.setLevel(Level.SEVERE);
        
        Logger sceneLogger = Logger.getLogger("javafx.scene");
        sceneLogger.setLevel(Level.SEVERE);
    }
}