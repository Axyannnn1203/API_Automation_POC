package com.api.automation.tests.booking;

import com.api.automation.base.BaseTest;
import com.api.automation.pojos.BookingRequest;
import com.api.automation.pojos.BookingDates;
import com.api.automation.pojos.CreateBookingResponse;
import com.api.automation.tests.dataprovider.BookingDataProvider;
import com.api.automation.utils.AllureUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.HashMap;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class BookingCrudE2ETest extends BaseTest {

    private static final ObjectMapper mapper = new ObjectMapper();

    @Test(dataProvider = "bookingFromExcel", dataProviderClass = BookingDataProvider.class)
    public void fullCrudFlowTest(BookingRequest bookingInput) throws Exception {

        // --------------------
        // 1️⃣ CREATE Booking (POST)
        // --------------------
        AllureUtils.attachRequest(
                mapper.writerWithDefaultPrettyPrinter().writeValueAsString(bookingInput)
        );

        Response createRawResponse =
                given()
                        .spec(requestSpec)
                        .body(bookingInput)
                        .when()
                        .post("/booking");

        AllureUtils.attachText("CREATE Status Code", String.valueOf(createRawResponse.statusCode()));
        AllureUtils.attachResponse(createRawResponse.asPrettyString());

        CreateBookingResponse createResponse =
                createRawResponse.then()
                        .statusCode(200)
                        .assertThat()
                        .body(matchesJsonSchemaInClasspath("schemas/BookingCreateSchema.json"))
                        .extract()
                        .as(CreateBookingResponse.class);

        int bookingId = createResponse.getBookingid();

        // --------------------
        // 2️⃣ GET Booking
        // --------------------
        Response getResponse =
                given()
                        .spec(requestSpec)
                        .when()
                        .get("/booking/" + bookingId);

        AllureUtils.attachText("GET Status Code", String.valueOf(getResponse.statusCode()));
        AllureUtils.attachResponse(getResponse.asPrettyString());

        getResponse.then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/BookingGetSchema.json"));

        BookingRequest getBooking = getResponse.as(BookingRequest.class);
        Assert.assertEquals(getBooking.getFirstname(), bookingInput.getFirstname());
        Assert.assertEquals(getBooking.getLastname(), bookingInput.getLastname());

        // --------------------
        // 3️⃣ UPDATE Booking (PUT)
        // --------------------
        BookingDates updateDates = new BookingDates();
        updateDates.setCheckin("2025-01-01");
        updateDates.setCheckout("2025-01-10");

        BookingRequest updateRequest = new BookingRequest();
        updateRequest.setFirstname("Updated");
        updateRequest.setLastname("E2E");
        updateRequest.setTotalprice(2000);
        updateRequest.setDepositpaid(false);
        updateRequest.setBookingdates(updateDates);
        updateRequest.setAdditionalneeds("Lunch");

        AllureUtils.attachRequest(
                mapper.writerWithDefaultPrettyPrinter().writeValueAsString(updateRequest)
        );

        Response updateResponseRaw =
                given()
                        .spec(requestSpec)
                        .body(updateRequest)
                        .when()
                        .put("/booking/" + bookingId);

        AllureUtils.attachText("PUT Status Code", String.valueOf(updateResponseRaw.statusCode()));
        AllureUtils.attachResponse(updateResponseRaw.asPrettyString());

        BookingRequest updateResponse =
                updateResponseRaw.then()
                        .statusCode(200)
                        .extract()
                        .as(BookingRequest.class);

        Assert.assertEquals(updateResponse.getFirstname(), "Updated");
        Assert.assertEquals(updateResponse.getTotalprice(), 2000);

        // --------------------
        // 4️⃣ PARTIAL UPDATE (PATCH)
        // --------------------
        HashMap<String, Object> patchPayload = new HashMap<>();
        patchPayload.put("firstname", "Patched");
        patchPayload.put("totalprice", 1800);

        AllureUtils.attachRequest(
                mapper.writerWithDefaultPrettyPrinter().writeValueAsString(patchPayload)
        );

        Response patchResponseRaw =
                given()
                        .spec(requestSpec)
                        .body(patchPayload)
                        .when()
                        .patch("/booking/" + bookingId);

        AllureUtils.attachText("PATCH Status Code", String.valueOf(patchResponseRaw.statusCode()));
        AllureUtils.attachResponse(patchResponseRaw.asPrettyString());

        BookingRequest patchResponse =
                patchResponseRaw.then()
                        .statusCode(200)
                        .extract()
                        .as(BookingRequest.class);

        Assert.assertEquals(patchResponse.getFirstname(), "Patched");
        Assert.assertEquals(patchResponse.getTotalprice(), 1800);
        Assert.assertEquals(patchResponse.getLastname(), "E2E");
        Assert.assertFalse(patchResponse.isDepositpaid());

        // --------------------
        // 5️⃣ DELETE Booking
        // --------------------
        Response deleteResponse =
                given()
                        .spec(requestSpec)
                        .when()
                        .delete("/booking/" + bookingId);

        AllureUtils.attachText("DELETE Status Code", String.valueOf(deleteResponse.statusCode()));
        AllureUtils.attachResponse(deleteResponse.asPrettyString());

        deleteResponse.then().statusCode(201);

        // Validate deletion
        given()
                .spec(requestSpec)
                .when()
                .get("/booking/" + bookingId)
                .then()
                .statusCode(404);
    }
}
