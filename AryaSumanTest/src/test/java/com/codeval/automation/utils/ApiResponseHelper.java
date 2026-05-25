package com.codeval.automation.utils;

import io.restassured.response.Response;

import static org.testng.Assert.*;

public class ApiResponseHelper {

    public static void assertStatusCode(Response response, int expected) {
        assertEquals(response.getStatusCode(), expected,
                "Expected status " + expected + " but got " + response.getStatusCode());
    }

    public static void assertFieldExists(Response response, String field) {
        assertNotNull(response.jsonPath().get(field),
                "Expected field '" + field + "' to exist in response");
    }

    public static void assertFieldEquals(Response response, String field, Object expected) {
        assertEquals(response.jsonPath().get(field), expected,
                "Expected field '" + field + "' to be '" + expected + "'");
    }

    public static void assertBodyContains(Response response, String text) {
        assertTrue(response.getBody().asString().contains(text),
                "Expected response body to contain: " + text);
    }

    public static String getField(Response response, String field) {
        return response.jsonPath().getString(field);
    }

    public static int getIntField(Response response, String field) {
        return response.jsonPath().getInt(field);
    }
}

