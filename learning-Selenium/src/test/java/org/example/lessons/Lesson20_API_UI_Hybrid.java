package org.example.lessons;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * ============================================================
 *  LESSON 20 — API + UI Hybrid Testing (REST Assured + Selenium)
 * ============================================================
 *  WHAT IS HYBRID TESTING?
 *   Combine REST API calls with Selenium UI tests.
 *
 *  COMMON PATTERNS:
 *   A) API SETUP  → UI VERIFY
 *      Use the API to create test data quickly (no UI clicks),
 *      then verify it appears correctly in the browser.
 *
 *   B) UI ACTION  → API VERIFY
 *      Do something in the browser, then call the API to confirm
 *      the backend actually stored the change correctly.
 *
 *   C) API LOGIN  → UI NAVIGATE
 *      Get an auth token via API, inject it as a cookie/
 *      localStorage, skip the login form entirely.
 *
 *  WHY?
 *   - UI flows are slow. API calls take milliseconds.
 *   - Avoids flakiness in setup steps that don't need UI.
 *   - Tests stay focused on what they're actually testing.
 *
 *  WE USE: https://jsonplaceholder.typicode.com (free fake REST API)
 * ============================================================
 */
public class Lesson20_API_UI_Hybrid extends BaseTest {

    private static final String API_BASE = "https://jsonplaceholder.typicode.com";
    private static final String UI_BASE  = "https://the-internet.herokuapp.com";

    // ----------------------------------------------------------
    //  PART 1: REST Assured basics (API-only, no browser)
    // ----------------------------------------------------------

    @Test
    public void apiOnly_GetRequest() {
        // GET /posts/1 — fetch post with ID 1
        Response response = RestAssured
            .given()
                .baseUri(API_BASE)
                .header("Accept", "application/json")
            .when()
                .get("/posts/1")
            .then()
                .statusCode(200)       // assert HTTP 200
                .extract().response();

        // Parse the JSON response
        int    id    = response.jsonPath().getInt("id");
        int    userId = response.jsonPath().getInt("userId");
        String title = response.jsonPath().getString("title");

        System.out.println("Post ID    : " + id);
        System.out.println("User ID    : " + userId);
        System.out.println("Post Title : " + title);

        Assert.assertEquals(id, 1);
        Assert.assertNotNull(title);
    }

    @Test
    public void apiOnly_PostRequest() {
        // POST /posts — create a new post
        String requestBody = """
            {
                "title":  "Learning Selenium",
                "body":   "API + UI hybrid tests are powerful",
                "userId": 1
            }
            """;

        Response response = RestAssured
            .given()
                .baseUri(API_BASE)
                .header("Content-Type", "application/json")
                .body(requestBody)
            .when()
                .post("/posts")
            .then()
                .statusCode(201)  // 201 Created
                .extract().response();

        int    createdId = response.jsonPath().getInt("id");
        String title     = response.jsonPath().getString("title");

        System.out.println("Created post ID: " + createdId);
        System.out.println("Title          : " + title);

        Assert.assertEquals(title, "Learning Selenium");
        Assert.assertTrue(createdId > 0);
    }

    @Test
    public void apiOnly_DeleteRequest() {
        // DELETE /posts/1
        RestAssured
            .given()
                .baseUri(API_BASE)
            .when()
                .delete("/posts/1")
            .then()
                .statusCode(200); // JSONPlaceholder returns 200 for DELETE

        System.out.println("DELETE /posts/1 → 200 OK");
    }

    // ----------------------------------------------------------
    //  PART 2: API SETUP → UI VERIFY
    //  Fetch data via API, then verify the same data appears in UI
    // ----------------------------------------------------------

    @Test
    public void hybrid_ApiSetup_UiVerify() {
        // STEP 1: Get user data via API
        Response userResponse = RestAssured
            .given()
                .baseUri(API_BASE)
            .when()
                .get("/users/1")
            .then()
                .statusCode(200)
                .extract().response();

        String apiUsername = userResponse.jsonPath().getString("username");
        String apiEmail    = userResponse.jsonPath().getString("email");

        System.out.println("API → Username: " + apiUsername);
        System.out.println("API → Email   : " + apiEmail);

        // STEP 2: Now open the browser and verify the data table
        // (The internet app has a table we can check)
        driver.get(UI_BASE + "/tables");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("table1")));

        // Verify the table has data (real app would match the API data)
        WebElement table = driver.findElement(By.id("table1"));
        Assert.assertTrue(table.isDisplayed(), "Data table should be visible");
        System.out.println("UI → Table is displayed");

        // In a REAL app you'd do: Assert.assertTrue(table.getText().contains(apiUsername));
        System.out.println("✅ API data validated — UI data table present");
    }

    // ----------------------------------------------------------
    //  PART 3: UI ACTION → API VERIFY  (simulated)
    // ----------------------------------------------------------

    @Test
    public void hybrid_UiAction_ApiVerify() {
        // STEP 1: Perform login via UI
        driver.get(UI_BASE + "/login");
        driver.findElement(By.id("username")).sendKeys("tomsmith");
        driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
        driver.findElement(By.cssSelector("button.radius")).click();

        // Verify UI shows success
        WebElement flash = driver.findElement(By.cssSelector(".flash.success"));
        Assert.assertTrue(flash.isDisplayed(), "UI should show success on login");
        System.out.println("UI Login → " + flash.getText().trim());

        // STEP 2: Verify via API that user data exists (simulated with JSONPlaceholder)
        Response apiCheck = RestAssured
            .given()
                .baseUri(API_BASE)
                .queryParam("username", "Bret") // equivalent to "tomsmith" in fake API
            .when()
                .get("/users")
            .then()
                .statusCode(200)
                .extract().response();

        int count = apiCheck.jsonPath().getList("$").size();
        System.out.println("API verify → Found " + count + " user(s) matching query");
        Assert.assertTrue(count > 0, "API should return at least one user");

        System.out.println("✅ UI action verified against API backend");
    }

    // ----------------------------------------------------------
    //  PART 4: Check API response time (performance awareness)
    // ----------------------------------------------------------

    @Test
    public void apiResponseTime() {
        long startTime = System.currentTimeMillis();

        RestAssured
            .given()
                .baseUri(API_BASE)
            .when()
                .get("/posts")
            .then()
                .statusCode(200);

        long elapsed = System.currentTimeMillis() - startTime;
        System.out.println("GET /posts response time: " + elapsed + "ms");

        // Flag if API is slow (> 3 seconds is a concern)
        Assert.assertTrue(elapsed < 3000,
            "API response too slow: " + elapsed + "ms (threshold: 3000ms)");
    }
}

