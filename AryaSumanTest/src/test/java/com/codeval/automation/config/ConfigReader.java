package com.codeval.automation.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Logger log = LoggerFactory.getLogger(ConfigReader.class);
    private static final Properties properties = new Properties();
    private static ConfigReader instance;

    private ConfigReader() {
        loadProperties();
    }

    public static synchronized ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }
        return instance;
    }

    private void loadProperties() {
        // Load base config
        loadFile("config/config.properties");

        // Load environment-specific overrides
        String env = properties.getProperty("env", "qa");
        String envFile = "config/config-" + env + ".properties";
        loadFile(envFile);

        // System property overrides
        Properties sysProps = System.getProperties();
        sysProps.forEach((key, value) -> {
            if (key.toString().startsWith("codeval.")) {
                properties.setProperty(key.toString().replace("codeval.", ""), value.toString());
            }
        });

        log.info("Configuration loaded for environment: {}", env);
    }

    private void loadFile(String fileName) {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (input != null) {
                properties.load(input);
                log.debug("Loaded config file: {}", fileName);
            } else {
                log.warn("Config file not found: {}", fileName);
            }
        } catch (IOException e) {
            log.error("Error loading config file: {}", fileName, e);
        }
    }

    public String get(String key) {
        return properties.getProperty(key);
    }

    public String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        String value = properties.getProperty(key);
        return value != null ? Integer.parseInt(value) : defaultValue;
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }

    public String getApiBaseUrl() { return get("api.base.url"); }
    public String getUiBaseUrl() { return get("ui.base.url"); }
    public String getBrowser() { return get("browser", "chrome"); }
    public boolean isHeadless() { return getBoolean("headless", true); }
    public int getImplicitWait() { return getInt("implicit.wait", 10); }
    public int getExplicitWait() { return getInt("explicit.wait", 20); }
    public String getAuthToken() { return get("api.auth.token"); }
}

