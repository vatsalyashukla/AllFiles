package org.example.lessons;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.example.base.BaseApiTest;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ============================================================
 *  LESSON 07 — Request & Response Specifications (Reusability)
 * ============================================================
 *  THE PROBLEM:
 *   Every test repeats the same boilerplate:
 *   - baseUri, contentType, Accept header
 *   - statusCode(200), Content-Type response header
 *
 *  THE SOLUTION: RequestSpecification + ResponseSpecification
 *   Define them ONCE, reuse in every test.
 *
 *  RequestSpecification → common request setup
 *  ResponseSpecification → common response assertions
 *
 *  BENEFIT: Change the base URL in ONE place, all tests update.
 * ============================================================
 */
public class Lesson07_Specifications extends BaseApiTest {

    // A more detailed request spec for this lesson
    private RequestSpecification postRequestSpec;

    // A response spec that asserts common things on every response
    private ResponseSpecification successResponseSpec;
    private ResponseSpecification createdResponseSpec;

    @BeforeClass
    @Override
    public void setUp() {
        super.setUp(); // sets up the base requestSpec

        // ── Request Spec ─────────────────────────────────────────
        postRequestSpec = new RequestSpecBuilder()
            .setBaseUri("https://jsonplaceholder.typicode.com")
            .setContentType(ContentType.JSON)
            .addHeader("Accept",       "application/json")
            .addHeader("X-Client-App", "api-learning-project")
            .log(LogDetail.ALL)
            .build();

        // ── Response Specs ────────────────────────────────────────
        // Shared assertions for 200 responses
        successResponseSpec = new ResponseSpecBuilder()
            .expectStatusCode(200)
            .expectContentType(ContentType.JSON)
            .expectResponseTime(lessThan(3000L))  // must respond < 3s
            .build();

        // Shared assertions for 201 Created responses
        createdResponseSpec = new ResponseSpecBuilder()
            .expectStatusCode(201)
            .expectContentType(ContentType.JSON)
            .expectBody("id", notNullValue())
            .build();
    }

    // ----------------------------------------------------------
    //  Tests using specifications
    // ----------------------------------------------------------

    @Test
    public void spec_GetPost() {
        given()
            .spec(postRequestSpec)
        .when()
            .get("/posts/1")
        .then()
            .spec(successResponseSpec)          // reuse common response assertions
            .body("id",    equalTo(1))
            .body("title", notNullValue());
    }

    @Test
    public void spec_GetAllPosts() {
        given()
            .spec(postRequestSpec)
        .when()
            .get("/posts")
        .then()
            .spec(successResponseSpec)
            .body("size()", equalTo(100));
    }

    @Test
    public void spec_CreatePost() {
        String body = """
            {
                "title": "Spec Test Post",
                "body":  "Using ResponseSpec",
                "userId": 1
            }
            """;

        given()
            .spec(postRequestSpec)
            .body(body)
        .when()
            .post("/posts")
        .then()
            .spec(createdResponseSpec)           // reuse 201 assertions
            .body("title", equalTo("Spec Test Post"));
    }

    @Test
    public void spec_CreateAnotherPost() {
        // Notice how clean this test is — no repeated boilerplate!
        String body = """
            {
                "title": "Another Post",
                "body":  "Clean test using specs",
                "userId": 2
            }
            """;

        given()
            .spec(postRequestSpec)
            .body(body)
        .when()
            .post("/posts")
        .then()
            .spec(createdResponseSpec)
            .body("userId", equalTo(2));
    }

    @Test
    public void spec_GetUser() {
        given()
            .spec(postRequestSpec)
        .when()
            .get("/users/1")
        .then()
            .spec(successResponseSpec)
            .body("id",       equalTo(1))
            .body("name",     notNullValue())
            .body("email",    notNullValue())
            .body("username", notNullValue());
    }
}

