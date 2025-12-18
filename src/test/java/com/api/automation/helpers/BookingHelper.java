package com.api.automation.helpers;

import com.api.automation.pojos.*;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class BookingHelper {

    public static int createBooking(RequestSpecification requestSpec) {

        BookingDates dates = new BookingDates();
        dates.setCheckin("2024-01-01");
        dates.setCheckout("2024-01-10");

        BookingRequest request = new BookingRequest();
        request.setFirstname("Aryan");
        request.setLastname("Helper");
        request.setTotalprice(999);
        request.setDepositpaid(true);
        request.setBookingdates(dates);
        request.setAdditionalneeds("Breakfast");

        CreateBookingResponse response =
                given()
                        .spec(requestSpec)
                        .body(request)
                        .when()
                        .post("/booking")
                        .then()
                        .statusCode(200)
                        .extract()
                        .as(CreateBookingResponse.class);

        return response.getBookingid();
    }
}
