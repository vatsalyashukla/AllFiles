package com.codeval.automation.context;

import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/**
 * Thread-safe scenario context for sharing state between step definition classes.
 * Managed per-scenario via PicoContainer DI.
 */
public class ScenarioContext {

    private final Map<String, Object> context = new HashMap<>();
    private Response lastApiResponse;

    public void set(String key, Object value) {
        context.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        return (T) context.get(key);
    }

    public Object get(String key) {
        return context.get(key);
    }

    public boolean containsKey(String key) {
        return context.containsKey(key);
    }

    public Response getLastApiResponse() {
        return lastApiResponse;
    }

    public void setLastApiResponse(Response response) {
        this.lastApiResponse = response;
    }

    public int getLastStatusCode() {
        return lastApiResponse != null ? lastApiResponse.getStatusCode() : -1;
    }

    public void clear() {
        context.clear();
        lastApiResponse = null;
    }
}

