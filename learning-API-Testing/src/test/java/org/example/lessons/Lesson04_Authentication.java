package org.example.lessons;

import io.restassured.response.Response;
import org.example.base.BaseApiTest;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * ============================================================
 *  LESSON 04 — Authentication
 * ============================================================
 *  MOST REAL-WORLD APIs ARE PROTECTED.
 *  You must prove who you are before accessing them.
 *
 *  TYPES COVERED:
 *   1. Basic Auth          → username:password in Base64 header
 *   2. Bearer Token (JWT)  → "Authorization: Bearer <token>"
 *   3. API Key             → a secret key in header or query param
 *   4. OAuth 2.0 (concept) → token from a separate auth endpoint
 *
 *  TEST APIs USED:
 *   - Basic Auth:   https://the-internet.herokuapp.com/basic_auth
 *   - Bearer/Token: https://reqres.in (free auth test API)
 *   - API Key:      https://reqres.in
 * ============================================================
 */
public class Lesson04_Authentication extends BaseApiTest {

    // ----------------------------------------------------------
    //  PART 1: BASIC AUTH
    //  Header: Authorization: Basic <Base64(user:pass)>
    // ----------------------------------------------------------

    @Test
    public void basicAuth_Success() {
        given()
            .auth().basic("admin", "admin")   // REST Assured encodes automatically
            .header("Accept", "application/json")
        .when()
            .get("https://the-internet.herokuapp.com/basic_auth")
        .then()
            .statusCode(200);

        System.out.println("Basic Auth → ✅ 200 OK");
    }

    @Test
    public void basicAuth_Failure() {
        given()
            .auth().basic("wrong", "credentials")
            .header("Accept", "application/json")
        .when()
            .get("https://the-internet.herokuapp.com/basic_auth")
        .then()
            .statusCode(401);  // Unauthorized

        System.out.println("Basic Auth wrong creds → ✅ 401 Unauthorized");
    }

    // ----------------------------------------------------------
    //  PART 2: BEARER TOKEN (using reqres.in)
    //  Step 1: Login via API → receive token
    //  Step 2: Use token in Authorization header for future calls
    // ----------------------------------------------------------

    @Test
    public void bearerToken_LoginAndGetToken() {
        String loginBody = """
            {
                "email":    "eve.holt@reqres.in",
                "password": "cityslicka"
            }
            """;

        // Step 1: POST /api/login → get token
        Response loginResponse =
            given()
                .baseUri("https://reqres.in")
                .contentType("application/json")
                .body(loginBody)
            .when()
                .post("/api/login")
            .then()
                .statusCode(200)
                .body("token", notNullValue())
                .extract().response();

        String token = loginResponse.jsonPath().getString("token");
        System.out.println("Received token: " + token);

        Assert.assertNotNull(token);
        Assert.assertTrue(token.length() > 0);
    }

    @Test
    public void bearerToken_UseTokenInRequest() {
        // Step 1: Get token
        String token = getAuthToken();
        System.out.println("Using token: " + token);

        // Step 2: Use it as Bearer token in the next request
        given()
            .baseUri("https://reqres.in")
            .header("Authorization", "Bearer " + token)
        .when()
            .get("/api/users/2")
        .then()
            .statusCode(200)
            .body("data.id", equalTo(2));

        System.out.println("Bearer Token request → ✅ 200 OK");
    }

    @Test
    public void bearerToken_RegisterAndLogin() {
        // Register
        String registerBody = """
            {
                "email":    "eve.holt@reqres.in",
                "password": "pistol"
            }
            """;

        Response registerResponse =
            given()
                .baseUri("https://reqres.in")
                .contentType("application/json")
                .body(registerBody)
            .when()
                .post("/api/register")
            .then()
                .statusCode(200)
                .body("id",    notNullValue())
                .body("token", notNullValue())
                .extract().response();

        int    userId = registerResponse.jsonPath().getInt("id");
        String token  = registerResponse.jsonPath().getString("token");

        System.out.println("Registered userId: " + userId);
        System.out.println("Token: " + token);

        Assert.assertNotNull(token);
    }

    // ----------------------------------------------------------
    //  PART 3: API KEY (in header or query param)
    // ----------------------------------------------------------

    @Test
    public void apiKey_InHeader() {
        // Some APIs use a custom header for the key
        given()
            .spec(requestSpec)
            .header("X-API-Key", "demo-api-key-12345")  // custom header
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200); // JSONPlaceholder ignores auth, but pattern shown

        System.out.println("API Key in header → pattern demonstrated ✅");
    }

    @Test
    public void apiKey_InQueryParam() {
        // Some APIs use a query param for the key
        given()
            .spec(requestSpec)
            .queryParam("api_key", "demo-api-key-12345")  // ?api_key=...
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200);

        System.out.println("API Key in query param → pattern demonstrated ✅");
    }

    // ----------------------------------------------------------
    //  PART 4: Unauthenticated request (shows 401 pattern)
    // ----------------------------------------------------------

    @Test
    public void noAuth_Returns401() {
        // reqres.in /api/login without credentials → 400 Bad Request
        given()
            .baseUri("https://reqres.in")
            .contentType("application/json")
            .body("{ \"email\": \"peter@klaven\" }")  // missing password field
        .when()
            .post("/api/login")
        .then()
            .statusCode(400)
            .body("error", equalTo("Missing password"));

        System.out.println("Missing creds → ✅ 400 with error message");
    }

    // ----------------------------------------------------------
    //  Helper: get a token (reused by other tests)
    // ----------------------------------------------------------

    private String getAuthToken() {
        return given()
            .baseUri("https://reqres.in")
            .contentType("application/json")
            .body("{ \"email\": \"eve.holt@reqres.in\", \"password\": \"cityslicka\" }")
        .when()
            .post("/api/login")
        .then()
            .statusCode(200)
            .extract()
            .jsonPath().getString("token");
    }
}

