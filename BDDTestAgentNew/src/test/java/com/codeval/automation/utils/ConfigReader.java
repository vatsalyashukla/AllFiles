package com.codeval.automation.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Properties properties = new Properties();
    private static ConfigReader instance;

    private ConfigReader() {
        String env = System.getProperty("environment", "config");
        String fileName = "config/" + env + ".properties";
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (input == null) {
                try (InputStream defaultInput = getClass().getClassLoader()
                        .getResourceAsStream("config/config.properties")) {
                    if (defaultInput != null) {
                        properties.load(defaultInput);
                    }
                }
            } else {
                properties.load(input);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config properties", e);
        }
    }

    public static synchronized ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }
        return instance;
    }

    public String get(String key) {
        return System.getProperty(key, properties.getProperty(key));
    }

    public String get(String key, String defaultValue) {
        String value = get(key);
        return value != null ? value : defaultValue;
    }

    public int getInt(String key, int defaultValue) {
        String value = get(key);
        return value != null ? Integer.parseInt(value) : defaultValue;
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String value = get(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }

    public String getApiBaseUrl() {
        return get("base.url.api");
    }

    public String getUiBaseUrl() {
        return get("base.url.ui");
    }

    public String getBrowser() {
        return get("browser", "chrome");
    }

    public boolean isHeadless() {
        return getBoolean("headless", true);
    }

    public int getExplicitWait() {
        return getInt("explicit.wait.seconds", 15);
    }

    public int getApiTimeout() {
        return getInt("api.timeout.seconds", 30);
    }
}

