package com.epam.codevalservices.api.clients;

import com.epam.codevalservices.exceptions.ApiClientException;
import com.epam.codevalservices.utils.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

/**
 * API client for question and assessment admin endpoints.
 * Covers user story: EPMICMPCOD-268 (admin-only route enforcement).
 *
 * Endpoints in scope:
 *   POST   /api/v1/questions
 *   PUT    /api/v1/questions/{id}
 *   DELETE /api/v1/questions/{id}
 *   PATCH  /api/v1/questions/{id}/archive
 *   POST   /api/v1/assessments
 *   PUT    /api/v1/assessments/{assessmentId}
 *   DELETE /api/v1/assessments/{assessmentId}
 */
public class QuestionApiClient {

    private final RequestSpecification baseSpec;

    public QuestionApiClient() {
        this.baseSpec = RestAssured.given()
                .baseUri(ConfigReader.getBaseUrl())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    /** POST /api/v1/questions — Admin creates question */
    public Response createQuestion(String jwt, Map<String, Object> questionPayload) {
        try {
            return baseSpec
                    .header("Authorization", "Bearer " + jwt)
                    .body(questionPayload)
                    .post("/api/v1/questions");
        } catch (Exception e) {
            throw new ApiClientException("Error calling POST /api/v1/questions", e);
        }
    }

    /** POST /api/v1/questions — without Authorization header */
    public Response createQuestionWithoutAuth(Map<String, Object> questionPayload) {
        try {
            return RestAssured.given()
                    .baseUri(ConfigReader.getBaseUrl())
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                    .body(questionPayload)
                    .post("/api/v1/questions");
        } catch (Exception e) {
            throw new ApiClientException("Error calling POST /api/v1/questions (no auth)", e);
        }
    }

    /** PUT /api/v1/questions/{id} — Admin updates question */
    public Response updateQuestion(String id, String jwt, Map<String, Object> questionPayload) {
        try {
            return baseSpec
                    .header("Authorization", "Bearer " + jwt)
                    .body(questionPayload)
                    .pathParam("id", id)
                    .put("/api/v1/questions/{id}");
        } catch (Exception e) {
            throw new ApiClientException("Error calling PUT /api/v1/questions/" + id, e);
        }
    }

    /** DELETE /api/v1/questions/{id} */
    public Response deleteQuestion(String id, String jwt) {
        try {
            return baseSpec
                    .header("Authorization", "Bearer " + jwt)
                    .pathParam("id", id)
                    .delete("/api/v1/questions/{id}");
        } catch (Exception e) {
            throw new ApiClientException("Error calling DELETE /api/v1/questions/" + id, e);
        }
    }

    /** DELETE /api/v1/questions/{id} — without auth */
    public Response deleteQuestionWithoutAuth(String id) {
        try {
            return RestAssured.given()
                    .baseUri(ConfigReader.getBaseUrl())
                    .accept(ContentType.JSON)
                    .pathParam("id", id)
                    .delete("/api/v1/questions/{id}");
        } catch (Exception e) {
            throw new ApiClientException("Error calling DELETE /api/v1/questions/" + id + " (no auth)", e);
        }
    }

    /** PATCH /api/v1/questions/{id}/archive — Admin archives question */
    public Response archiveQuestion(String id, String jwt) {
        try {
            return baseSpec
                    .header("Authorization", "Bearer " + jwt)
                    .pathParam("id", id)
                    .patch("/api/v1/questions/{id}/archive");
        } catch (Exception e) {
            throw new ApiClientException("Error calling PATCH /api/v1/questions/" + id + "/archive", e);
        }
    }

    /** POST /api/v1/assessments — Admin creates assessment */
    public Response createAssessment(String jwt, Map<String, Object> assessmentPayload) {
        try {
            return baseSpec
                    .header("Authorization", "Bearer " + jwt)
                    .body(assessmentPayload)
                    .post("/api/v1/assessments");
        } catch (Exception e) {
            throw new ApiClientException("Error calling POST /api/v1/assessments", e);
        }
    }

    /** POST /api/v1/assessments — without auth */
    public Response createAssessmentWithoutAuth(Map<String, Object> assessmentPayload) {
        try {
            return RestAssured.given()
                    .baseUri(ConfigReader.getBaseUrl())
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                    .body(assessmentPayload)
                    .post("/api/v1/assessments");
        } catch (Exception e) {
            throw new ApiClientException("Error calling POST /api/v1/assessments (no auth)", e);
        }
    }

    /** PUT /api/v1/assessments/{assessmentId} — Admin updates assessment */
    public Response updateAssessment(String assessmentId, String jwt, Map<String, Object> payload) {
        try {
            return baseSpec
                    .header("Authorization", "Bearer " + jwt)
                    .body(payload)
                    .pathParam("assessmentId", assessmentId)
                    .put("/api/v1/assessments/{assessmentId}");
        } catch (Exception e) {
            throw new ApiClientException("Error calling PUT /api/v1/assessments/" + assessmentId, e);
        }
    }

    /** DELETE /api/v1/assessments/{assessmentId} */
    public Response deleteAssessment(String assessmentId, String jwt) {
        try {
            return baseSpec
                    .header("Authorization", "Bearer " + jwt)
                    .pathParam("assessmentId", assessmentId)
                    .delete("/api/v1/assessments/{assessmentId}");
        } catch (Exception e) {
            throw new ApiClientException("Error calling DELETE /api/v1/assessments/" + assessmentId, e);
        }
    }

    /** DELETE /api/v1/assessments/{assessmentId} — without auth */
    public Response deleteAssessmentWithoutAuth(String assessmentId) {
        try {
            return RestAssured.given()
                    .baseUri(ConfigReader.getBaseUrl())
                    .accept(ContentType.JSON)
                    .pathParam("assessmentId", assessmentId)
                    .delete("/api/v1/assessments/{assessmentId}");
        } catch (Exception e) {
            throw new ApiClientException("Error calling DELETE /api/v1/assessments/" + assessmentId + " (no auth)", e);
        }
    }
}
