package com.epam.codevalservices.utils;

import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/**
 * Thread-safe scenario context for sharing state across steps within a single scenario.
 */
public final class ScenarioContext {

    private static final ThreadLocal<Map<String, Object>> context =
            ThreadLocal.withInitial(HashMap::new);

    private ScenarioContext() {
    }

    public static void set(String key, Object value) {
        context.get().put(key, value);
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(String key, Class<T> type) {
        return (T) context.get().get(key);
    }

    public static String getString(String key) {
        Object value = context.get().get(key);
        return value != null ? value.toString() : null;
    }

    public static void setJwt(String jwt) {
        set("jwt", jwt);
    }

    public static String getJwt() {
        return getString("jwt");
    }

    public static void setResponse(Response response) {
        set("response", response);
    }

    public static Response getResponse() {
        return get("response", Response.class);
    }

    public static void clear() {
        context.get().clear();
        context.remove();
    }
}

