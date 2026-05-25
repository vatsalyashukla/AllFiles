package com.epam.codevalservices.api.clients;

import com.epam.codevalservices.exceptions.ApiClientException;
import com.epam.codevalservices.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * API client for authentication endpoints.
 * Covers user stories: EPMICMPCOD-269 (JWT issuance), EPMICMPCOD-268 (auth route access).
 *
 * Endpoints in scope:
 *   POST /api/v1/auth/signup
 *   POST /api/v1/auth/login
 */
public class AuthApiClient {

    private final RequestSpecification baseSpec;

    public AuthApiClient() {
        this.baseSpec = given()
                .baseUri(ConfigReader.getBaseUrl())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    /**
     * Registers a new user account.
     * Used in test setup — all signup users receive USER role by default.
     */
    public Response signup(String email, String password) {
        try {
            return baseSpec
                    .body(Map.of("email", email, "password", password))
                    .post("/api/v1/auth/signup");
        } catch (Exception e) {
            throw new ApiClientException(
                    "Error calling POST /api/v1/auth/signup", e);
        }
    }

    /**
     * Authenticates a user and returns a signed JWT.
     * US-EPMICMPCOD-269: AC-2 — successful login returns signed JWT.
     */
    public Response login(String email, String password) {
        try {
            return baseSpec
                    .body(Map.of("email", email, "password", password))
                    .post("/api/v1/auth/login");
        } catch (Exception e) {
            throw new ApiClientException(
                    "Error calling POST /api/v1/auth/login", e);
        }
    }

    /**
     * Sends a login request with no body.
     * US-EPMICMPCOD-269: TC-AUTH-269-008 — missing body returns error.
     */
    public Response loginWithoutBody() {
        try {
            return baseSpec.post("/api/v1/auth/login");
        } catch (Exception e) {
            throw new ApiClientException(
                    "Error calling POST /api/v1/auth/login (no body)", e);
        }
    }

    /**
     * Sends a login with raw JSON string body — for malformed JSON, null fields, partial payload tests.
     */
    public Response loginWithRawBody(String rawJsonBody) {
        try {
            return baseSpec
                    .body(rawJsonBody)
                    .post("/api/v1/auth/login");
        } catch (Exception e) {
            throw new ApiClientException(
                    "Error calling POST /api/v1/auth/login (raw body)", e);
        }
    }

    /**
     * Sends a login with a custom Content-Type header (e.g. text/plain).
     */
    public Response loginWithContentType(String contentType, String body) {
        try {
            return given()
                    .baseUri(ConfigReader.getBaseUrl())
                    .header("Content-Type", contentType)
                    .accept(ContentType.JSON)
                    .body(body)
                    .post("/api/v1/auth/login");
        } catch (Exception e) {
            throw new ApiClientException(
                    "Error calling POST /api/v1/auth/login (custom content-type)", e);
        }
    }

    /**
     * Sends a login request with only some fields (for missing field validation).
     */
    public Response loginWithPartialPayload(Map<String, Object> partialPayload) {
        try {
            return baseSpec
                    .body(partialPayload)
                    .post("/api/v1/auth/login");
        } catch (Exception e) {
            throw new ApiClientException(
                    "Error calling POST /api/v1/auth/login (partial payload)", e);
        }
    }
}
