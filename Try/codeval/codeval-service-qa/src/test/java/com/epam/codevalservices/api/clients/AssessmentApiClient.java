package com.epam.codevalservices.api.clients;

import com.epam.codevalservices.exceptions.ApiClientException;
import com.epam.codevalservices.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * API client for assessment detail endpoints.
 * Covers user story: EPMICMPCOD-277 (authorized assessment details for assigned users).
 *
 * Endpoint in scope: GET /api/v1/assessments/{assessmentId}/detail
 */
public class AssessmentApiClient {

    private final RequestSpecification baseSpec;

    public AssessmentApiClient() {
        this.baseSpec = RestAssured.given()
                .baseUri(ConfigReader.getBaseUrl())
                .accept(ContentType.JSON);
    }

    /** US-EPMICMPCOD-277: AC-2 — assessment detail for assigned assessment returns user-facing data. */
    public Response getAssessmentDetail(String assessmentId, String jwt) {
        try {
            return baseSpec
                    .header("Authorization", "Bearer " + jwt)
                    .pathParam("assessmentId", assessmentId)
                    .get("/api/v1/assessments/{assessmentId}/detail");
        } catch (Exception e) {
            throw new ApiClientException(
                    "Error calling GET /api/v1/assessments/" + assessmentId + "/detail", e);
        }
    }

    /** US-EPMICMPCOD-268: AC-3 — missing auth on protected route returns 401. */
    public Response getAssessmentDetailWithoutAuth(String assessmentId) {
        try {
            return RestAssured.given()
                    .baseUri(ConfigReader.getBaseUrl())
                    .accept(ContentType.JSON)
                    .pathParam("assessmentId", assessmentId)
                    .get("/api/v1/assessments/{assessmentId}/detail");
        } catch (Exception e) {
            throw new ApiClientException(
                    "Error calling GET /api/v1/assessments/" + assessmentId + "/detail (no auth)", e);
        }
    }
}
