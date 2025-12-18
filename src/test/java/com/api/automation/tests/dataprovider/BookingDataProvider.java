package com.api.automation.tests.dataprovider;

import com.api.automation.pojos.BookingDates;
import com.api.automation.pojos.BookingRequest;
import com.api.automation.tests.datadriven.Booking;
import org.testng.annotations.DataProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class BookingDataProvider {

    private static final String JSON_PATH = "src/test/resources/testdata/bookingData.json";
    private static final String CSV_PATH = "src/test/resources/testdata/bookingData.csv";
    private static final String EXCEL_PATH = "src/test/resources/testdata/bookingData.xlsx";

    // -------- JSON DataProvider --------
    @DataProvider(name = "bookingFromJSON")
    public static Object[][] bookingFromJSON() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Booking[] bookings = mapper.readValue(new File(JSON_PATH), Booking[].class);

        Object[][] data = new Object[bookings.length][1];
        for (int i = 0; i < bookings.length; i++) {
            data[i][0] = convertToBookingRequest(bookings[i]);
        }
        return data;
    }

    // -------- CSV DataProvider --------
    @DataProvider(name = "bookingFromCSV")
    public static Object[][] bookingFromCSV() throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(CSV_PATH));
        Object[][] data = new Object[lines.size() - 1][1]; // skip header

        for (int i = 1; i < lines.size(); i++) {
            String[] cols = lines.get(i).split(",");
            Booking b = new Booking();
            b.firstname = cols[0];
            b.lastname = cols[1];
            b.totalprice = Integer.parseInt(cols[2]);
            b.depositpaid = Boolean.parseBoolean(cols[3]);
            Booking.BookingDates dates = new Booking.BookingDates();
            dates.checkin = cols[4];
            dates.checkout = cols[5];
            b.bookingdates = dates;
            b.additionalneeds = cols[6];
            data[i - 1][0] = convertToBookingRequest(b);
        }
        return data;
    }

    // -------- Excel DataProvider --------
    @DataProvider(name = "bookingFromExcel")
    public static Object[][] bookingFromExcel() throws IOException {
        FileInputStream fis = new FileInputStream(EXCEL_PATH);
        Workbook workbook = WorkbookFactory.create(fis);
        Sheet sheet = workbook.getSheetAt(0);

        Object[][] data = new Object[sheet.getPhysicalNumberOfRows() - 1][1]; // skip header
        for (int i = 1; i < sheet.getPhysicalNumberOfRows(); i++) {
            Row row = sheet.getRow(i);
            Booking b = new Booking();
            b.firstname = getCellValueAsString(row.getCell(0));
            b.lastname = getCellValueAsString(row.getCell(1));
            b.totalprice = Integer.parseInt(getCellValueAsString(row.getCell(2)));
            b.depositpaid = Boolean.parseBoolean(getCellValueAsString(row.getCell(3)));
            Booking.BookingDates dates = new Booking.BookingDates();
            dates.checkin = getCellValueAsString(row.getCell(4));
            dates.checkout = getCellValueAsString(row.getCell(5));
            b.bookingdates = dates;
            b.additionalneeds = getCellValueAsString(row.getCell(6));
            data[i - 1][0] = convertToBookingRequest(b);
        }
        workbook.close();
        fis.close();
        return data;
    }

    // -------- Helper method to handle different cell types --------
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    double d = cell.getNumericCellValue();
                    if (d == Math.floor(d)) return String.valueOf((int)d);
                    else return String.valueOf(d);
                }
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: return cell.getCellFormula();
            case BLANK: return "";
            default: return "";
        }
    }

    // -------- Helper method to convert Booking -> BookingRequest --------
    private static BookingRequest convertToBookingRequest(Booking b) {
        BookingRequest request = new BookingRequest();
        BookingDates dates = new BookingDates();
        dates.setCheckin(b.bookingdates.checkin);
        dates.setCheckout(b.bookingdates.checkout);
        request.setBookingdates(dates);

        request.setFirstname(b.firstname);
        request.setLastname(b.lastname);
        request.setTotalprice(b.totalprice);
        request.setDepositpaid(b.depositpaid);
        request.setAdditionalneeds(b.additionalneeds);

        return request;
    }
}
