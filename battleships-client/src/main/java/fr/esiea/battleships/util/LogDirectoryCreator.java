package fr.esiea.battleships.util;

import java.nio.file.Files;
import java.nio.file.Paths;

public class LogDirectoryCreator {
    public static void createLogDirectory() {
        String logDir = "logs";
        if (!Files.exists(Paths.get(logDir))) {
            try {
                Files.createDirectories(Paths.get(logDir));
            } catch (Exception e) {
                System.err.println("Failed to create log directory: " + e.getMessage());
            }
        }
    }
}