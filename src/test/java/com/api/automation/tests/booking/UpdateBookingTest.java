package com.api.automation.tests.booking;

import com.api.automation.base.BaseTest;
import com.api.automation.helpers.BookingHelper;
import com.api.automation.pojos.BookingDates;
import com.api.automation.pojos.BookingRequest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class UpdateBookingTest extends BaseTest {

    private int bookingId;

    @BeforeMethod
    public void setupBooking() {
        bookingId = BookingHelper.createBooking(requestSpec);
    }

    @Test
    public void shouldUpdateBookingSuccessfully_usingPUT() {

        // Updated payload (full replacement)
        BookingDates dates = new BookingDates();
        dates.setCheckin("2024-02-01");
        dates.setCheckout("2024-02-15");

        BookingRequest updatedRequest = new BookingRequest();
        updatedRequest.setFirstname("Updated");
        updatedRequest.setLastname("User");
        updatedRequest.setTotalprice(2000);
        updatedRequest.setDepositpaid(false);
        updatedRequest.setBookingdates(dates);
        updatedRequest.setAdditionalneeds("Lunch");

        // PUT call
        Response response =
                given()
                        .spec(requestSpec)
                        .body(updatedRequest)
                        .when()
                        .put("/booking/" + bookingId);

        // Status code validation
        response.then().statusCode(200);

        // Field validation
        BookingRequest updatedBooking =
                response.as(BookingRequest.class);

        Assert.assertEquals(updatedBooking.getFirstname(), "Updated");
        Assert.assertEquals(updatedBooking.getLastname(), "User");
        Assert.assertEquals(updatedBooking.getTotalprice(), 2000);
        Assert.assertFalse(updatedBooking.isDepositpaid());
        Assert.assertEquals(updatedBooking.getAdditionalneeds(), "Lunch");
        Assert.assertEquals(
                updatedBooking.getBookingdates().getCheckin(),
                "2024-02-01"
        );
    }
}
