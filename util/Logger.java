package util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static final String LOG_DIR = "logs";
    private static final String LOG_FILE = LOG_DIR + "/app.log";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // ANSI Colors for Console Logging
    private static final String RESET = "\u001B[0m";
    private static final String GRAY = "\u001B[90m";
    private static final String CYAN = "\u001B[36m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";

    static {
        File dir = new File(LOG_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static void info(String message) {
        log("INFO", CYAN, message);
    }

    public static void warn(String message) {
        log("WARN", YELLOW, message);
    }

    public static void error(String message) {
        log("ERROR", RED, message);
    }

    public static void error(String message, Throwable t) {
        log("ERROR", RED, message + " - " + t.getMessage());
        logToFile("ERROR", message, t);
    }

    public static void debug(String message) {
        log("DEBUG", GRAY, message);
    }

    private static void log(String level, String color, String message) {
        String timestamp = LocalDateTime.now().format(formatter);
        // Console Output (Colorized)
        System.out.println(color + "[" + timestamp + "] [" + level + "] " + message + RESET);
        // File Output (No colors)
        logToFile(level, message, null);
    }

    private static synchronized void logToFile(String level, String message, Throwable t) {
        String timestamp = LocalDateTime.now().format(formatter);
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            out.println("[" + timestamp + "] [" + level + "] " + message);
            if (t != null) {
                t.printStackTrace(out);
            }
        } catch (IOException e) {
            System.err.println("Failed to write log to file: " + e.getMessage());
        }
    }
}
