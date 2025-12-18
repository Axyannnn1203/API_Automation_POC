package com.api.automation.tests;

import com.api.automation.base.BaseTest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class RequestSpecTest extends BaseTest {

    @Test
    public void verifyRequestSpec() {
        given()
                .log().all()
                .when()
                .get("/ping")
                .then()
                .log().all()
                .statusCode(201);

    }
}
