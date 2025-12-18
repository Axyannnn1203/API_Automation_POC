package com.api.automation.tests.negative;

import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class BookingNegativeTests {

    // Base URI
    static {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com"; // replace with your API
    }

    // 1️⃣ Invalid Booking Date
    @Test
    public void testInvalidBookingDate() {
        String invalidBooking = "{ \"date\": \"invalid-date\", \"name\": \"John\" }";

        ValidatableResponse response = given()
                .header("Content-Type", "application/json")
                .body(invalidBooking)
                .when()
                .post("/booking")
                .then();

        int status = response.extract().statusCode();
        System.out.println("Response: " + response.extract().body().asString());
        Assert.assertTrue(status >= 400, "Expected client/server error, but got " + status);
    }

    // 2️⃣ Invalid JSON
    @Test
    public void testInvalidJSON() {
        String invalidJSON = "{ invalid json }"; // malformed

        ValidatableResponse response = given()
                .header("Content-Type", "application/json")
                .body(invalidJSON)
                .when()
                .post("/booking")
                .then();

        int status = response.extract().statusCode();
        System.out.println("Response: " + response.extract().body().asString());
        Assert.assertTrue(status >= 400, "Expected client/server error, but got " + status);
    }

    // 3️⃣ Invalid Token
    @Test
    public void testInvalidToken() {
        String booking = "{ \"date\": \"2025-12-16\", \"name\": \"John\" }";

        ValidatableResponse response = given()
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer invalidtoken123")
                .body(booking)
                .when()
                .post("/booking")
                .then();

        int status = response.extract().statusCode();
        System.out.println("Response: " + response.extract().body().asString());
        Assert.assertTrue(status >= 400, "Expected client/server error, but got " + status);
    }

    // 4️⃣ Missing Required Fields
    @Test
    public void testMissingRequiredFields() {
        String bookingMissingFields = "{ \"name\": \"John\" }"; // missing date

        ValidatableResponse response = given()
                .header("Content-Type", "application/json")
                .body(bookingMissingFields)
                .when()
                .post("/booking")
                .then();

        int status = response.extract().statusCode();
        System.out.println("Response: " + response.extract().body().asString());
        Assert.assertTrue(status >= 400, "Expected client/server error, but got " + status);
    }
}
