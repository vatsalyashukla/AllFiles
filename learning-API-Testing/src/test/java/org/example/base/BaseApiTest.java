package org.example.base;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

/**
 * ============================================================
 *  BASE TEST CLASS
 * ============================================================
 *  Sets up a shared RequestSpecification for all tests:
 *   - base URL          → so you don't repeat it every test
 *   - default headers   → Content-Type, Accept
 *   - logging           → log request + response on failure
 *
 *  All lesson classes extend this.
 * ============================================================
 */
public class BaseApiTest {

    // Shared specification — all lessons will inherit this
    protected RequestSpecification requestSpec;

    // The free public test API we'll use throughout the course
    protected static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    @BeforeClass
    public void setUp() {
        requestSpec = new RequestSpecBuilder()
            .setBaseUri(BASE_URL)
            .setContentType(ContentType.JSON)         // default Content-Type header
            .addHeader("Accept", "application/json")  // default Accept header
            .log(LogDetail.ALL)                       // log request details on failure
            .build();

        // Also set globally so RestAssured.given() picks it up
        RestAssured.baseURI = BASE_URL;
    }
}

