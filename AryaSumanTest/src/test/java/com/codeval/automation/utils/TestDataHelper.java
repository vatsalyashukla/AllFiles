package com.codeval.automation.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Map;

public class TestDataHelper {

    private static final Logger log = LoggerFactory.getLogger(TestDataHelper.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static Map<String, Object> loadJsonAsMap(String filePath) {
        try (InputStream is = TestDataHelper.class.getClassLoader().getResourceAsStream(filePath)) {
            if (is == null) {
                throw new RuntimeException("Test data file not found: " + filePath);
            }
            return objectMapper.readValue(is, new TypeReference<>() {});
        } catch (Exception e) {
            log.error("Failed to load test data from: {}", filePath, e);
            throw new RuntimeException("Failed to load test data", e);
        }
    }

    public static <T> T loadJson(String filePath, Class<T> clazz) {
        try (InputStream is = TestDataHelper.class.getClassLoader().getResourceAsStream(filePath)) {
            if (is == null) {
                throw new RuntimeException("Test data file not found: " + filePath);
            }
            return objectMapper.readValue(is, clazz);
        } catch (Exception e) {
            log.error("Failed to load test data from: {}", filePath, e);
            throw new RuntimeException("Failed to load test data", e);
        }
    }
}

