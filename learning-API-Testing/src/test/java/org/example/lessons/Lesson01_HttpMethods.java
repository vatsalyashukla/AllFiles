package org.example.lessons;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.base.BaseApiTest;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ============================================================
 *  LESSON 01 — REST Basics & HTTP Methods
 * ============================================================
 *  WHAT IS AN API?
 *   An API (Application Programming Interface) lets two systems
 *   talk to each other. A REST API uses HTTP.
 *
 *  5 CORE HTTP METHODS:
 *   GET    → read/fetch data          (no body sent)
 *   POST   → create new data          (body required)
 *   PUT    → replace entire resource  (body required)
 *   PATCH  → update part of resource  (body required)
 *   DELETE → delete a resource        (usually no body)
 *
 *  HTTP STATUS CODES (must know):
 *   200 OK           → success (GET, PUT, PATCH, DELETE)
 *   201 Created      → resource created (POST)
 *   204 No Content   → success, nothing returned (DELETE sometimes)
 *   400 Bad Request  → client sent invalid data
 *   401 Unauthorized → not logged in
 *   403 Forbidden    → logged in but no permission
 *   404 Not Found    → resource doesn't exist
 *   500 Server Error → bug on the server
 *
 *  REST ASSURED PATTERN:
 *   given()  → set up request (headers, body, params)
 *   .when()  → perform the action (GET, POST, etc.)
 *   .then()  → assert the response
 * ============================================================
 */
public class Lesson01_HttpMethods extends BaseApiTest {

    // ----------------------------------------------------------
    //  GET — Fetch data
    // ----------------------------------------------------------

    @Test
    public void get_SinglePost() {
        // GET /posts/1 → fetch post with ID 1
        given()
            .spec(requestSpec)
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)                        // assert HTTP status
            .body("id",     equalTo(1))             // assert JSON field
            .body("userId", equalTo(1))
            .body("title",  notNullValue())         // field exists and is not null
            .body("body",   not(emptyString()));    // field is not empty
    }

    @Test
    public void get_AllPosts() {
        // GET /posts → fetch all posts (returns an array)
        given()
            .spec(requestSpec)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .body("size()",   equalTo(100))  // array has 100 items
            .body("[0].id",   equalTo(1))    // first item's id = 1
            .body("[0].userId", equalTo(1));
    }

    @Test
    public void get_NotFound() {
        // GET /posts/9999 → resource doesn't exist → 404
        given()
            .spec(requestSpec)
        .when()
            .get("/posts/9999")
        .then()
            .statusCode(404);
    }

    // ----------------------------------------------------------
    //  POST — Create data
    // ----------------------------------------------------------

    @Test
    public void post_CreateNewPost() {
        // Request body as a String (JSON)
        String body = """
            {
                "title":  "My First API Test",
                "body":   "Learning REST Assured is fun!",
                "userId": 1
            }
            """;

        given()
            .spec(requestSpec)
            .body(body)
        .when()
            .post("/posts")
        .then()
            .statusCode(201)                               // 201 Created
            .body("title",  equalTo("My First API Test"))
            .body("userId", equalTo(1))
            .body("id",     notNullValue());               // server assigned an id
    }

    // ----------------------------------------------------------
    //  PUT — Replace entire resource
    // ----------------------------------------------------------

    @Test
    public void put_ReplacePost() {
        String body = """
            {
                "id":     1,
                "title":  "Updated Title",
                "body":   "Updated body content",
                "userId": 1
            }
            """;

        given()
            .spec(requestSpec)
            .body(body)
        .when()
            .put("/posts/1")
        .then()
            .statusCode(200)
            .body("title", equalTo("Updated Title"))
            .body("id",    equalTo(1));
    }

    // ----------------------------------------------------------
    //  PATCH — Update part of resource
    // ----------------------------------------------------------

    @Test
    public void patch_UpdateTitle() {
        // Only sending the field we want to change
        String body = """
            {
                "title": "Patched Title Only"
            }
            """;

        given()
            .spec(requestSpec)
            .body(body)
        .when()
            .patch("/posts/1")
        .then()
            .statusCode(200)
            .body("title", equalTo("Patched Title Only"))
            .body("id",    equalTo(1));  // id still present (only title changed)
    }

    // ----------------------------------------------------------
    //  DELETE — Remove a resource
    // ----------------------------------------------------------

    @Test
    public void delete_Post() {
        given()
            .spec(requestSpec)
        .when()
            .delete("/posts/1")
        .then()
            .statusCode(200);  // JSONPlaceholder returns 200 (some APIs return 204)

        System.out.println("DELETE /posts/1 → ✅ 200 OK");
    }

    // ----------------------------------------------------------
    //  Extracting the response to do further assertions
    // ----------------------------------------------------------

    @Test
    public void get_AndExtractResponse() {
        Response response =
            given()
                .spec(requestSpec)
            .when()
                .get("/posts/5")
            .then()
                .statusCode(200)
                .extract().response();   // ← store the full response

        // Now extract individual values using JsonPath
        int    id     = response.jsonPath().getInt("id");
        int    userId = response.jsonPath().getInt("userId");
        String title  = response.jsonPath().getString("title");

        System.out.println("ID     : " + id);
        System.out.println("UserID : " + userId);
        System.out.println("Title  : " + title);

        Assert.assertEquals(id, 5);
        Assert.assertNotNull(title);
    }
}

