package com.api.automation.tests.booking;

import com.api.automation.base.BaseTest;
import com.api.automation.helpers.BookingHelper;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class DeleteBookingTest extends BaseTest {

    private int bookingId;

    @BeforeMethod
    public void setupBooking() {
        bookingId = BookingHelper.createBooking(requestSpec);
    }

    @Test
    public void shouldDeleteBookingSuccessfully() {

        // DELETE call
        Response deleteResponse =
                given()
                        .spec(requestSpec)
                        .when()
                        .delete("/booking/" + bookingId);

        // Status code validation
        deleteResponse.then().statusCode(201);

        // Validate deletion by trying to GET the same booking
        Response getResponse =
                given()
                        .spec(requestSpec)
                        .when()
                        .get("/booking/" + bookingId);

        getResponse.then().statusCode(404);
    }
}
