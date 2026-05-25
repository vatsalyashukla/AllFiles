package org.example.lessons;

import io.restassured.response.Response;
import org.example.base.BaseApiTest;
import org.example.models.Comment;
import org.example.models.Post;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ============================================================
 *  LESSON 03 — Deserialisation: JSON ↔ Java Objects
 * ============================================================
 *  WHAT IS DESERIALISATION?
 *   Converting a JSON response body into a Java object.
 *   Instead of using jsonPath().getString("title") everywhere,
 *   you map the entire JSON to a Java class (POJO).
 *
 *  WHY USE POJOs?
 *   - Type safety (compiler catches typos)
 *   - Cleaner test code
 *   - Reuse the same model class across many tests
 *   - Easy to build request bodies from objects (serialisation)
 *
 *  TWO DIRECTIONS:
 *   JSON  → Java    = deserialisation  (reading a response)
 *   Java  → JSON    = serialisation    (building a request body)
 *
 *  TOOLS: Jackson (added to pom.xml)
 *   Rest Assured uses Jackson automatically when you call
 *   .as(Post.class) or .body(postObject)
 *
 *  See models/Post.java and models/Comment.java
 * ============================================================
 */
public class Lesson03_Deserialisation extends BaseApiTest {

    // ----------------------------------------------------------
    //  PART 1: Deserialise a single object
    // ----------------------------------------------------------

    @Test
    public void deserialise_SinglePost() {
        // .as(Post.class) → REST Assured uses Jackson to map JSON → Post
        Post post =
            given()
                .spec(requestSpec)
            .when()
                .get("/posts/1")
            .then()
                .statusCode(200)
                .extract()
                .as(Post.class);  // ← JSON → Java object

        System.out.println("Deserialised: " + post);

        Assert.assertEquals(post.getId(),     1);
        Assert.assertEquals(post.getUserId(), 1);
        Assert.assertNotNull(post.getTitle());
        Assert.assertNotNull(post.getBody());
    }

    // ----------------------------------------------------------
    //  PART 2: Deserialise an array into a List
    // ----------------------------------------------------------

    @Test
    public void deserialise_ListOfPosts() {
        Response response =
            given()
                .spec(requestSpec)
                .queryParam("userId", 1)
            .when()
                .get("/posts")
            .then()
                .statusCode(200)
                .extract().response();

        // Convert JSON array → List<Post>
        List<Post> posts = Arrays.asList(response.as(Post[].class));

        System.out.println("Total posts for user 1: " + posts.size());
        posts.forEach(p -> System.out.println("  " + p));

        Assert.assertEquals(posts.size(), 10);
        posts.forEach(p -> Assert.assertEquals(p.getUserId(), 1));
    }

    @Test
    public void deserialise_Comments() {
        Response response =
            given()
                .spec(requestSpec)
                .pathParam("postId", 1)
            .when()
                .get("/posts/{postId}/comments")
            .then()
                .statusCode(200)
                .extract().response();

        List<Comment> comments = Arrays.asList(response.as(Comment[].class));

        System.out.println("Comments for post 1: " + comments.size());
        comments.forEach(c -> System.out.println("  " + c));

        Assert.assertEquals(comments.size(), 5);
        // All emails should contain "@"
        comments.forEach(c ->
            Assert.assertTrue(c.getEmail().contains("@"),
                "Email should be valid: " + c.getEmail())
        );
    }

    // ----------------------------------------------------------
    //  PART 3: Serialise a Java object → JSON (request body)
    // ----------------------------------------------------------

    @Test
    public void serialise_PostObjectAsBody() {
        // Build a Post object (no id — server will assign it)
        Post newPost = new Post(1, "Serialised Post", "This body was a Java object!");

        // REST Assured serialises the Post object to JSON automatically
        Post created =
            given()
                .spec(requestSpec)
                .body(newPost)   // ← Java object → JSON body
            .when()
                .post("/posts")
            .then()
                .statusCode(201)
                .extract()
                .as(Post.class); // ← response JSON → Java object

        System.out.println("Created: " + created);

        Assert.assertEquals(created.getTitle(),  "Serialised Post");
        Assert.assertEquals(created.getUserId(), 1);
        Assert.assertNotNull(created.getId());
    }

    // ----------------------------------------------------------
    //  PART 4: JsonPath — navigate complex nested JSON
    // ----------------------------------------------------------

    @Test
    public void jsonPath_NestedFields() {
        // /users/1 returns a nested JSON with "address", "company" etc.
        Response response =
            given()
                .spec(requestSpec)
            .when()
                .get("/users/1")
            .then()
                .statusCode(200)
                .extract().response();

        // Access nested fields using dot-notation
        String name    = response.jsonPath().getString("name");
        String city    = response.jsonPath().getString("address.city");
        String company = response.jsonPath().getString("company.name");
        String lat     = response.jsonPath().getString("address.geo.lat");

        System.out.println("Name    : " + name);
        System.out.println("City    : " + city);
        System.out.println("Company : " + company);
        System.out.println("Lat     : " + lat);

        Assert.assertNotNull(name);
        Assert.assertNotNull(city);
        Assert.assertNotNull(company);
    }

    @Test
    public void jsonPath_FilterList() {
        Response response =
            given()
                .spec(requestSpec)
            .when()
                .get("/posts")
            .then()
                .statusCode(200)
                .extract().response();

        // JsonPath GPath: find all titles where userId == 1
        List<String> titlesForUser1 = response.jsonPath()
            .getList("findAll { it.userId == 1 }.title");

        System.out.println("Titles for userId=1: " + titlesForUser1.size());
        titlesForUser1.forEach(t -> System.out.println("  - " + t));

        Assert.assertEquals(titlesForUser1.size(), 10);
    }
}

