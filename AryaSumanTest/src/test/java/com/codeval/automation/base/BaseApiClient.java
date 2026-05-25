package com.codeval.automation.base;

import com.codeval.automation.config.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public abstract class BaseApiClient {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final ConfigReader config = ConfigReader.getInstance();

    protected RequestSpecification baseRequest() {
        return RestAssured.given()
                .baseUri(config.getApiBaseUrl())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("Authorization", "Bearer " + config.getAuthToken())
                .log().all();
    }

    protected Response get(String endpoint) {
        log.info("GET {}", endpoint);
        return baseRequest().get(endpoint).then().log().all().extract().response();
    }

    protected Response post(String endpoint, Object body) {
        log.info("POST {}", endpoint);
        return baseRequest().body(body).post(endpoint).then().log().all().extract().response();
    }

    protected Response post(String endpoint, Map<String, Object> body) {
        log.info("POST {}", endpoint);
        return baseRequest().body(body).post(endpoint).then().log().all().extract().response();
    }

    protected Response put(String endpoint, Object body) {
        log.info("PUT {}", endpoint);
        return baseRequest().body(body).put(endpoint).then().log().all().extract().response();
    }

    protected Response delete(String endpoint) {
        log.info("DELETE {}", endpoint);
        return baseRequest().delete(endpoint).then().log().all().extract().response();
    }
}

