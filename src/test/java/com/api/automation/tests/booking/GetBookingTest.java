package com.api.automation.tests.booking;

import com.api.automation.base.BaseTest;
import com.api.automation.helpers.BookingHelper;
import com.api.automation.pojos.BookingRequest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class GetBookingTest extends BaseTest {

    private int bookingId;

    @BeforeMethod
    public void createTestData() {
        bookingId = BookingHelper.createBooking(requestSpec);
    }

    @Test
    public void shouldGetBookingByIdSuccessfully() {

        Response response =
                given()
                        .spec(requestSpec)
                        .when()
                        .get("/booking/" + bookingId);

        response.then().statusCode(200);

        BookingRequest booking =
                response.as(BookingRequest.class);

        Assert.assertEquals(booking.getFirstname(), "Aryan");
        Assert.assertEquals(booking.getLastname(), "Helper");
        Assert.assertEquals(booking.getTotalprice(), 999);
        Assert.assertTrue(booking.isDepositpaid());
    }
}
