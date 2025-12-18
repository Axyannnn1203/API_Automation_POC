package com.api.automation.base;

import com.api.automation.builders.RequestSpecFactory;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

public class BaseTest {

    protected RequestSpecification requestSpec;

    static {
        // 🔥 FORCE Allure results into target/allure-results
        System.setProperty("allure.results.directory", "target/allure-results");
    }

    @BeforeClass
    public void setup() {
        requestSpec = RequestSpecFactory.getRequestSpec();
    }
}
