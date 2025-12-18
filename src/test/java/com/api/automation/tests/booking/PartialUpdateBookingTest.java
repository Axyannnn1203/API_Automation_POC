package com.api.automation.tests.booking;

import com.api.automation.base.BaseTest;
import com.api.automation.helpers.BookingHelper;
import com.api.automation.pojos.BookingRequest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class PartialUpdateBookingTest extends BaseTest {

    private int bookingId;

    @BeforeMethod
    public void setupBooking() {
        bookingId = BookingHelper.createBooking(requestSpec);
    }

    @Test
    public void shouldPartiallyUpdateBooking_usingPATCH() {

        // Only updating firstname & totalprice
        Map<String, Object> patchPayload = new HashMap<>();
        patchPayload.put("firstname", "Patched");
        patchPayload.put("totalprice", 1800);

        Response response =
                given()
                        .spec(requestSpec)
                        .body(patchPayload)
                        .when()
                        .patch("/booking/" + bookingId);

        // Status code validation
        response.then().statusCode(200);

        BookingRequest updatedBooking =
                response.as(BookingRequest.class);

        // Field validation (updated)
        Assert.assertEquals(updatedBooking.getFirstname(), "Patched");
        Assert.assertEquals(updatedBooking.getTotalprice(), 1800);

        // Field validation (unchanged)
        Assert.assertEquals(updatedBooking.getLastname(), "Helper");
        Assert.assertTrue(updatedBooking.isDepositpaid());
    }
}
