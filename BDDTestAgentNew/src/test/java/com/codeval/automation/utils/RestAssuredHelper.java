package com.codeval.automation.utils;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class RestAssuredHelper {

    private static RequestSpecification baseSpec;

    public static RequestSpecification getBaseSpec() {
        if (baseSpec == null) {
            ConfigReader config = ConfigReader.getInstance();
            baseSpec = new RequestSpecBuilder()
                    .setBaseUri(config.getApiBaseUrl())
                    .setContentType(ContentType.JSON)
                    .setAccept(ContentType.JSON)
                    .log(LogDetail.ALL)
                    .build();
            RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        }
        return baseSpec;
    }

    public static void reset() {
        baseSpec = null;
        RestAssured.reset();
    }
}

