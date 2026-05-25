package org.example.lessons;

import io.restassured.response.Response;
import org.example.base.BaseApiTest;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ============================================================
 *  LESSON 02 — Query Params, Path Params & Headers
 * ============================================================
 *  THREE WAYS TO PASS DATA IN A REQUEST:
 *
 *  1. PATH PARAMETER  → part of the URL itself
 *     Example: GET /posts/1       (1 is the path param)
 *     Use when: identifying a specific resource
 *
 *  2. QUERY PARAMETER → appended after "?" in the URL
 *     Example: GET /posts?userId=1&_limit=5
 *     Use when: filtering, sorting, pagination
 *
 *  3. HEADERS → key-value pairs sent alongside the request
 *     Example: Authorization: Bearer <token>
 *              Content-Type: application/json
 *     Use when: auth tokens, content negotiation, custom metadata
 * ============================================================
 */
public class Lesson02_Params_Headers extends BaseApiTest {

    // ----------------------------------------------------------
    //  PART 1: PATH PARAMETERS
    // ----------------------------------------------------------

    @Test
    public void pathParam_GetSpecificPost() {
        int postId = 3;

        given()
            .spec(requestSpec)
            .pathParam("id", postId)       // define the variable
        .when()
            .get("/posts/{id}")            // use it in the URL with {id}
        .then()
            .statusCode(200)
            .body("id", equalTo(postId));

        System.out.println("Fetched post with id: " + postId);
    }

    @Test
    public void pathParam_GetCommentsForPost() {
        // GET /posts/1/comments → get comments for post #1
        given()
            .spec(requestSpec)
            .pathParam("postId", 1)
        .when()
            .get("/posts/{postId}/comments")
        .then()
            .statusCode(200)
            .body("size()",        equalTo(5))  // post 1 has exactly 5 comments
            .body("[0].postId",    equalTo(1))
            .body("[0].email",     notNullValue());
    }

    // ----------------------------------------------------------
    //  PART 2: QUERY PARAMETERS
    // ----------------------------------------------------------

    @Test
    public void queryParam_FilterByUserId() {
        // GET /posts?userId=1 → get all posts by user 1
        Response response =
            given()
                .spec(requestSpec)
                .queryParam("userId", 1)   // adds ?userId=1 to the URL
            .when()
                .get("/posts")
            .then()
                .statusCode(200)
                .body("size()", equalTo(10)) // user 1 has 10 posts
                .extract().response();

        // Verify every returned post belongs to userId=1
        List<Integer> userIds = response.jsonPath().getList("userId");
        System.out.println("Returned posts: " + userIds.size());
        for (int uid : userIds) {
            Assert.assertEquals(uid, 1, "All posts should belong to userId 1");
        }
    }

    @Test
    public void queryParam_MultipleFilters() {
        // GET /comments?postId=1 → comments for post 1
        given()
            .spec(requestSpec)
            .queryParam("postId", 1)
        .when()
            .get("/comments")
        .then()
            .statusCode(200)
            .body("size()",     equalTo(5))
            .body("[0].postId", equalTo(1));
    }

    @Test
    public void queryParam_Pagination() {
        // GET /posts?_start=0&_limit=5 → first 5 posts (JSONPlaceholder supports this)
        Response response =
            given()
                .spec(requestSpec)
                .queryParam("_start", 0)
                .queryParam("_limit", 5)
            .when()
                .get("/posts")
            .then()
                .statusCode(200)
                .body("size()", equalTo(5))
                .extract().response();

        List<Map<String, Object>> posts = response.jsonPath().getList("$");
        System.out.println("Page 1 posts:");
        posts.forEach(p -> System.out.println("  id=" + p.get("id") + " | " + p.get("title")));
    }

    // ----------------------------------------------------------
    //  PART 3: REQUEST HEADERS
    // ----------------------------------------------------------

    @Test
    public void header_CustomHeader() {
        given()
            .spec(requestSpec)
            .header("X-Custom-Header", "learning-api-testing")  // custom header
            .header("Accept-Language", "en-US")
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200);

        System.out.println("Request sent with custom headers ✅");
    }

    @Test
    public void header_ReadResponseHeaders() {
        Response response =
            given()
                .spec(requestSpec)
            .when()
                .get("/posts/1")
            .then()
                .statusCode(200)
                // Assert a response header
                .header("Content-Type", containsString("application/json"))
                .extract().response();

        // Print all response headers
        System.out.println("Response Headers:");
        response.getHeaders().forEach(h ->
            System.out.println("  " + h.getName() + ": " + h.getValue())
        );

        // Assert specific headers
        String contentType = response.getHeader("Content-Type");
        System.out.println("\nContent-Type: " + contentType);
        Assert.assertTrue(contentType.contains("application/json"));
    }

    @Test
    public void header_ResponseTime() {
        Response response =
            given()
                .spec(requestSpec)
            .when()
                .get("/posts")
            .then()
                .statusCode(200)
                .extract().response();

        long responseTimeMs = response.getTime();
        System.out.println("Response time: " + responseTimeMs + "ms");

        Assert.assertTrue(responseTimeMs < 3000,
            "Response should be under 3 seconds, was: " + responseTimeMs + "ms");
    }
}

