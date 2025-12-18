package com.api.automation.tests.auth;

import com.api.automation.base.BaseTest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class AuthHeaderTest extends BaseTest {

    @Test
    public void verifyAuthorizedRequest() {

        given()
                .log().headers()
                .when()
                .get("/booking")
                .then()
                .statusCode(200);
    }
}
