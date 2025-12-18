package com.api.automation.tests.datadriven;

import com.api.automation.pojos.BookingRequest;
import com.api.automation.tests.dataprovider.BookingDataProvider;
import com.api.automation.utils.AllureUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class BookingDataDrivenTest {

    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
    }

    @Test(dataProvider = "bookingFromJSON", dataProviderClass = BookingDataProvider.class)
    public void testBookingWithJSON(BookingRequest bookingRequest) throws Exception {
        runBookingTest(bookingRequest);
    }

    @Test(dataProvider = "bookingFromCSV", dataProviderClass = BookingDataProvider.class)
    public void testBookingWithCSV(BookingRequest bookingRequest) throws Exception {
        runBookingTest(bookingRequest);
    }

    @Test(dataProvider = "bookingFromExcel", dataProviderClass = BookingDataProvider.class)
    public void testBookingWithExcel(BookingRequest bookingRequest) throws Exception {
        runBookingTest(bookingRequest);
    }

    private void runBookingTest(BookingRequest bookingRequest) throws Exception {

        // ✅ Convert POJO → JSON (correct replacement for JsonPath.from)
        String requestJson = mapper
                .writerWithDefaultPrettyPrinter()
                .writeValueAsString(bookingRequest);

        Response response = given()
                .header("Content-Type", "application/json")
                .body(bookingRequest)
                .when()
                .post("/booking");

        int statusCode = response.getStatusCode();
        String responseJson = response.getBody().asPrettyString();

        // ✅ Use EXISTING Allure utility
        AllureUtils.attachRequest(requestJson);
        AllureUtils.attachText("Status Code", String.valueOf(statusCode));
        AllureUtils.attachResponse(responseJson);

        Assert.assertEquals(statusCode, 200);
    }
}
