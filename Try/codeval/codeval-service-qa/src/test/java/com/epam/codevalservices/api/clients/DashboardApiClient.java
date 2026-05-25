package com.epam.codevalservices.api.clients;

import com.epam.codevalservices.exceptions.ApiClientException;
import com.epam.codevalservices.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * API client for the user dashboard endpoint.
 * Covers user story: EPMICMPCOD-276 (user dashboard assessment summaries).
 *
 * Endpoint in scope: GET /api/v1/dashboard
 */
public class DashboardApiClient {

    private final RequestSpecification baseSpec;

    public DashboardApiClient() {
        this.baseSpec = RestAssured.given()
                .baseUri(ConfigReader.getBaseUrl())
                .accept(ContentType.JSON);
    }

    /** US-EPMICMPCOD-276: AC-1 — returns only user's assigned assessments. */
    public Response getDashboard(String jwt) {
        try {
            return baseSpec
                    .header("Authorization", "Bearer " + jwt)
                    .get("/api/v1/dashboard");
        } catch (Exception e) {
            throw new ApiClientException("Error calling GET /api/v1/dashboard", e);
        }
    }

    /** US-EPMICMPCOD-276: AC-3 — missing token rejected before data is resolved. */
    public Response getDashboardWithoutAuth() {
        try {
            return RestAssured.given()
                    .baseUri(ConfigReader.getBaseUrl())
                    .accept(ContentType.JSON)
                    .get("/api/v1/dashboard");
        } catch (Exception e) {
            throw new ApiClientException("Error calling GET /api/v1/dashboard (no auth)", e);
        }
    }

    /** US-EPMICMPCOD-268: BR-1 — custom Authorization header scheme test on dashboard route. */
    public Response getDashboardWithHeader(String headerName, String headerValue) {
        try {
            return RestAssured.given()
                    .baseUri(ConfigReader.getBaseUrl())
                    .accept(ContentType.JSON)
                    .header(headerName, headerValue)
                    .get("/api/v1/dashboard");
        } catch (Exception e) {
            throw new ApiClientException("Error calling GET /api/v1/dashboard (custom header)", e);
        }
    }
}
