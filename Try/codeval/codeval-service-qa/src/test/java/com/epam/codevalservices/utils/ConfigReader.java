package com.epam.codevalservices.utils;

import com.epam.codevalservices.exceptions.ConfigFileNotFoundException;
import com.epam.codevalservices.exceptions.ConfigurationException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigReader {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = ConfigReader.class.getClassLoader()
                .getResourceAsStream("config-qa/config.properties")) {
            if (input == null) {
                throw new ConfigFileNotFoundException(
                        "Configuration file 'config-qa/config.properties' not found on classpath");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new ConfigFileNotFoundException(
                    "Failed to load configuration file 'config-qa/config.properties'", e);
        }
    }

    private ConfigReader() {
    }

    public static String getProperty(String key) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = properties.getProperty(key);
        }
        if (value == null || value.isBlank()) {
            throw new ConfigurationException(
                    "Configuration property '" + key + "' is missing or blank");
        }
        return value.trim();
    }

    public static String getProperty(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = properties.getProperty(key);
        }
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value.trim();
    }

    public static String getBaseUrl() {
        return getProperty("base.url");
    }
}

