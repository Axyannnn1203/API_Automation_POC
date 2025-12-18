package com.api.automation.tests.booking;

import com.api.automation.base.BaseTest;
import com.api.automation.pojos.*;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class CreateBookingTest extends BaseTest {

    @Test
    public void shouldCreateBookingSuccessfully() {

        // Arrange (Payload as per Swagger)
        BookingDates dates = new BookingDates();
        dates.setCheckin("2024-01-01");
        dates.setCheckout("2024-01-10");

        BookingRequest request = new BookingRequest();
        request.setFirstname("Aryan");
        request.setLastname("Automation");
        request.setTotalprice(1200);
        request.setDepositpaid(true);
        request.setBookingdates(dates);
        request.setAdditionalneeds("Breakfast");

        // Act
        Response response =
                given()
                        .spec(requestSpec)
                        .body(request)
                        .when()
                        .post("/booking");

        // Assert
        response.then().statusCode(200);

        CreateBookingResponse bookingResponse =
                response.as(CreateBookingResponse.class);

        Assert.assertTrue(
                bookingResponse.getBookingid() > 0,
                "Booking ID should be generated"
        );

        Assert.assertEquals(
                bookingResponse.getBooking().getFirstname(),
                "Aryan"
        );
    }
}
