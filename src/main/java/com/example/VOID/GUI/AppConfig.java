package com.example.VOID.GUI;

import org.yaml.snakeyaml.Yaml;
import java.io.InputStream;
import java.util.Map;

public class AppConfig {
    private int windowWidth = 1200;
    private int windowHeight = 800;
    private int minWidth = 900;
    private int minHeight = 600;
    private String windowTitle = "VOID Messenger";

    // Theme colors
    private String primaryColor = "#7b68ee";
    private String backgroundColor = "#1a1a2e";

    public static AppConfig load() {
        AppConfig config = new AppConfig();
        try {
            Yaml yaml = new Yaml();
            InputStream input = AppConfig.class.getResourceAsStream("/application.yaml");
            if (input != null) {
                Map<String, Object> data = yaml.load(input);

                Map<String, Object> window = (Map<String, Object>) data.get("window");
                if (window != null) {
                    config.windowWidth = (int) window.getOrDefault("width", 1200);
                    config.windowHeight = (int) window.getOrDefault("height", 800);
                    config.minWidth = (int) window.getOrDefault("minWidth", 900);
                    config.minHeight = (int) window.getOrDefault("minHeight", 600);
                    config.windowTitle = (String) window.getOrDefault("title", "VOID Messenger");
                }

                Map<String, Object> theme = (Map<String, Object>) data.get("theme");
                if (theme != null) {
                    config.primaryColor = (String) theme.getOrDefault("primary", "#7b68ee");
                    config.backgroundColor = (String) theme.getOrDefault("background", "#1a1a2e");
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load config: " + e.getMessage());
        }
        return config;
    }

    // Getters
    public int getWindowWidth() { return windowWidth; }
    public int getWindowHeight() { return windowHeight; }
    public int getMinWidth() { return minWidth; }
    public int getMinHeight() { return minHeight; }
    public String getWindowTitle() { return windowTitle; }
    public String getPrimaryColor() { return primaryColor; }
    public String getBackgroundColor() { return backgroundColor; }
}