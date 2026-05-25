package com.codeval.automation.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class TestDataUtils {

    private static final Logger log = LoggerFactory.getLogger(TestDataUtils.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String loadPayload(String relativePath) {
        String fullPath = "testdata/payloads/" + relativePath;
        try (InputStream is = TestDataUtils.class.getClassLoader().getResourceAsStream(fullPath)) {
            if (is == null) {
                throw new RuntimeException("Payload file not found: " + fullPath);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load payload: " + fullPath, e);
        }
    }

    public static JsonNode loadPayloadAsJson(String relativePath) {
        try {
            return objectMapper.readTree(loadPayload(relativePath));
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse payload as JSON: " + relativePath, e);
        }
    }

    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }
}

