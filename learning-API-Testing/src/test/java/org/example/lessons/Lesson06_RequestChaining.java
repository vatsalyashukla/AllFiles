package org.example.lessons;

import io.restassured.response.Response;
import org.example.base.BaseApiTest;
import org.example.models.Post;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ============================================================
 *  LESSON 06 — Request Chaining (End-to-End API Flows)
 * ============================================================
 *  WHAT IS CHAINING?
 *   Using the output of one API call as the INPUT of the next.
 *   This simulates real user flows:
 *     1. Create a user  → get userId
 *     2. Create a post  → use userId, get postId
 *     3. Add a comment  → use postId, get commentId
 *     4. Verify it all  → GET and assert
 *     5. Clean up       → DELETE
 *
 *  THIS IS THE CORE OF REAL API TEST AUTOMATION.
 * ============================================================
 */
public class Lesson06_RequestChaining extends BaseApiTest {

    // ----------------------------------------------------------
    //  CHAIN 1: Create Post → Read It → Verify → Delete
    // ----------------------------------------------------------

    @Test
    public void chain_CreateReadDelete() {
        // ── STEP 1: CREATE ──────────────────────────────────────
        Post newPost = new Post(1, "Chained Test Post", "Created in step 1");

        Response createResponse =
            given()
                .spec(requestSpec)
                .body(newPost)
            .when()
                .post("/posts")
            .then()
                .statusCode(201)
                .extract().response();

        int createdId = createResponse.jsonPath().getInt("id");
        System.out.println("STEP 1 — Created post id: " + createdId);
        Assert.assertTrue(createdId > 0);

        // ── STEP 2: READ (using id from step 1) ─────────────────
        // NOTE: JSONPlaceholder is fake — it won't actually persist
        // the created post, but real APIs would. Pattern is the same.
        Post retrieved =
            given()
                .spec(requestSpec)
            .when()
                .get("/posts/" + createdId)   // use id from step 1
            .then()
                .statusCode(200)
                .extract().as(Post.class);

        System.out.println("STEP 2 — Retrieved: " + retrieved);

        // ── STEP 3: UPDATE ──────────────────────────────────────
        retrieved.setTitle("Updated in step 3");

        given()
            .spec(requestSpec)
            .body(retrieved)
        .when()
            .put("/posts/" + retrieved.getId())
        .then()
            .statusCode(200)
            .body("title", equalTo("Updated in step 3"));

        System.out.println("STEP 3 — Updated title to: Updated in step 3");

        // ── STEP 4: DELETE ──────────────────────────────────────
        given()
            .spec(requestSpec)
        .when()
            .delete("/posts/" + retrieved.getId())
        .then()
            .statusCode(200);

        System.out.println("STEP 4 — Deleted post id: " + retrieved.getId());
        System.out.println("✅ Full CRUD chain complete");
    }

    // ----------------------------------------------------------
    //  CHAIN 2: Get User → Get Their Posts → Check Comments
    // ----------------------------------------------------------

    @Test
    public void chain_UserPostsComments() {
        // ── STEP 1: GET a user ──────────────────────────────────
        Response userResponse =
            given()
                .spec(requestSpec)
            .when()
                .get("/users/1")
            .then()
                .statusCode(200)
                .extract().response();

        int    userId   = userResponse.jsonPath().getInt("id");
        String userName = userResponse.jsonPath().getString("name");
        System.out.println("STEP 1 — User: " + userName + " (id=" + userId + ")");

        // ── STEP 2: GET posts by this user ──────────────────────
        Response postsResponse =
            given()
                .spec(requestSpec)
                .queryParam("userId", userId)   // use userId from step 1
            .when()
                .get("/posts")
            .then()
                .statusCode(200)
                .extract().response();

        int postCount = postsResponse.jsonPath().getList("$").size();
        int firstPostId = postsResponse.jsonPath().getInt("[0].id");
        System.out.println("STEP 2 — " + userName + " has " + postCount + " posts");
        System.out.println("          First post id: " + firstPostId);

        Assert.assertTrue(postCount > 0);

        // ── STEP 3: GET comments on the first post ──────────────
        Response commentsResponse =
            given()
                .spec(requestSpec)
                .queryParam("postId", firstPostId)  // use postId from step 2
            .when()
                .get("/comments")
            .then()
                .statusCode(200)
                .extract().response();

        int commentCount = commentsResponse.jsonPath().getList("$").size();
        System.out.println("STEP 3 — Post " + firstPostId + " has " + commentCount + " comments");

        // All comments have valid email addresses
        commentsResponse.jsonPath().getList("email", String.class)
            .forEach(email -> {
                Assert.assertTrue(email.contains("@"),
                    "Invalid email: " + email);
                System.out.println("          Comment email: " + email);
            });

        System.out.println("✅ User → Posts → Comments chain complete");
    }

    // ----------------------------------------------------------
    //  CHAIN 3: Verify data consistency across endpoints
    // ----------------------------------------------------------

    @Test
    public void chain_CrossEndpointConsistency() {
        // Get a post
        Response postResponse =
            given()
                .spec(requestSpec)
            .when()
                .get("/posts/1")
            .then()
                .statusCode(200)
                .extract().response();

        int postId = postResponse.jsonPath().getInt("id");
        int userId = postResponse.jsonPath().getInt("userId");

        // Get the user who wrote it
        Response userResponse =
            given()
                .spec(requestSpec)
            .when()
                .get("/users/" + userId)
            .then()
                .statusCode(200)
                .extract().response();

        int retrievedUserId = userResponse.jsonPath().getInt("id");
        String userName = userResponse.jsonPath().getString("name");

        // Consistency check: userId in post == id in user
        Assert.assertEquals(retrievedUserId, userId,
            "User ID should match across endpoints");

        System.out.println("Post " + postId + " was written by: " + userName + " (id=" + retrievedUserId + ")");
        System.out.println("✅ Cross-endpoint data consistency verified");
    }
}

