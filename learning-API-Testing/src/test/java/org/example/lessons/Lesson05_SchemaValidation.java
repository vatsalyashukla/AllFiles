package org.example.lessons;

import org.example.base.BaseApiTest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * ============================================================
 *  LESSON 05 — JSON Schema Validation
 * ============================================================
 *  WHAT IS JSON SCHEMA?
 *   A JSON document that DESCRIBES the structure of another
 *   JSON document — field names, types, required fields, etc.
 *
 *  WHY VALIDATE SCHEMA?
 *   When the backend is updated, they might:
 *   - Rename a field (title → postTitle)
 *   - Change a type  (id: String → id: Integer)
 *   - Remove a required field
 *
 *   Without schema validation your tests might pass even though
 *   the contract is broken. Schema validation catches this.
 *
 *  HOW:
 *   1. Write a schema JSON file in src/test/resources/
 *   2. Use matchesJsonSchemaInClasspath("schema.json")
 *
 *  Schema files are in: src/test/resources/schemas/
 * ============================================================
 */
public class Lesson05_SchemaValidation extends BaseApiTest {

    @Test
    public void validatePostSchema() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            // Validate response body matches the JSON schema file
            .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));

        System.out.println("Post schema validation → ✅ passed");
    }

    @Test
    public void validateUserSchema() {
        given()
            .spec(requestSpec)
        .when()
            .get("/users/1")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));

        System.out.println("User schema validation → ✅ passed");
    }

    @Test
    public void validateCommentListSchema() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts/1/comments")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/comments-list-schema.json"));

        System.out.println("Comments list schema validation → ✅ passed");
    }
}

