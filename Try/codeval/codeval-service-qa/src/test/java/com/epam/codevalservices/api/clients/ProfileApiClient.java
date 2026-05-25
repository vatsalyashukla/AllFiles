package com.epam.codevalservices.api.clients;

import com.epam.codevalservices.exceptions.ApiClientException;
import com.epam.codevalservices.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * API client for the user profile endpoint.
 * Covers user story: EPMICMPCOD-277 (profile resolution from JWT identity).
 *
 * Endpoint in scope: GET /api/v1/profile
 */
public class ProfileApiClient {

    private final RequestSpecification baseSpec;

    public ProfileApiClient() {
        this.baseSpec = RestAssured.given()
                .baseUri(ConfigReader.getBaseUrl())
                .accept(ContentType.JSON);
    }

    /** US-EPMICMPCOD-277: AC-1 — profile resolved from JWT, not caller-supplied ID. */
    public Response getProfile(String jwt) {
        try {
            return baseSpec
                    .header("Authorization", "Bearer " + jwt)
                    .get("/api/v1/profile");
        } catch (Exception e) {
            throw new ApiClientException("Error calling GET /api/v1/profile", e);
        }
    }

    /** US-EPMICMPCOD-268: AC-3 — missing auth header on protected route returns 401. */
    public Response getProfileWithoutAuth() {
        try {
            return RestAssured.given()
                    .baseUri(ConfigReader.getBaseUrl())
                    .accept(ContentType.JSON)
                    .get("/api/v1/profile");
        } catch (Exception e) {
            throw new ApiClientException("Error calling GET /api/v1/profile (no auth)", e);
        }
    }

    /** US-EPMICMPCOD-277: AC-1 — profile ignores caller-supplied userId query param. */
    public Response getProfileWithQueryParam(String jwt, String paramName, String paramValue) {
        try {
            return RestAssured.given()
                    .baseUri(ConfigReader.getBaseUrl())
                    .accept(ContentType.JSON)
                    .header("Authorization", "Bearer " + jwt)
                    .queryParam(paramName, paramValue)
                    .get("/api/v1/profile");
        } catch (Exception e) {
            throw new ApiClientException("Error calling GET /api/v1/profile (query param)", e);
        }
    }

    /** US-EPMICMPCOD-268: BR-1 — custom Authorization header scheme test. */
    public Response getProfileWithHeader(String headerName, String headerValue) {
        try {
            return RestAssured.given()
                    .baseUri(ConfigReader.getBaseUrl())
                    .accept(ContentType.JSON)
                    .header(headerName, headerValue)
                    .get("/api/v1/profile");
        } catch (Exception e) {
            throw new ApiClientException("Error calling GET /api/v1/profile (custom header)", e);
        }
    }
}
