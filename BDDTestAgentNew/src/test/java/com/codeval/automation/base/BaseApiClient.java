package com.codeval.automation.base;

import com.codeval.automation.utils.ConfigReader;
import com.codeval.automation.utils.RestAssuredHelper;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.restassured.RestAssured.given;

/**
 * Base class for all API Client classes. Provides common REST operations.
 */
public abstract class BaseApiClient {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final ConfigReader config = ConfigReader.getInstance();

    protected RequestSpecification getRequestSpec() {
        return given().spec(RestAssuredHelper.getBaseSpec());
    }

    protected Response get(String path) {
        log.info("GET {}", path);
        return getRequestSpec().get(path).then().extract().response();
    }

    protected Response post(String path, Object body) {
        log.info("POST {}", path);
        return getRequestSpec().body(body).post(path).then().extract().response();
    }

    protected Response post(String path, String jsonBody) {
        log.info("POST {} with body", path);
        return getRequestSpec().body(jsonBody).post(path).then().extract().response();
    }

    protected Response put(String path, Object body) {
        log.info("PUT {}", path);
        return getRequestSpec().body(body).put(path).then().extract().response();
    }

    protected Response delete(String path) {
        log.info("DELETE {}", path);
        return getRequestSpec().delete(path).then().extract().response();
    }
}

