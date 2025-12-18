package com.towerdefense.util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.function.Consumer;

/**
 * Utility class for logging game events to savunma_gunlugu.txt
 */
public class Logger {
    private static PrintWriter writer;
    private static final String LOG_FILE = "savunma_gunlugu.txt";
    private static Consumer<String> guiLogHandler;
    
    static {
        try {
            writer = new PrintWriter(new FileWriter(LOG_FILE, false));
        } catch (IOException e) {
            System.err.println("Error creating log file: " + e.getMessage());
        }
    }
    
    // GUI log handler'ını ayarlar
    public static void setGuiLogHandler(Consumer<String> handler) {
        guiLogHandler = handler;
    }
    
    // Log mesajı yazar (dosya, GUI ve konsol)
    public static void log(String message) {
        if (writer != null) {
            writer.println(message);
            writer.flush();
        }
        if (guiLogHandler != null) {
            guiLogHandler.accept(message);
        }
        System.out.println(message);
    }
    
    // Log dosyasını kapatır
    public static void close() {
        if (writer != null) {
            writer.close();
        }
    }
}


