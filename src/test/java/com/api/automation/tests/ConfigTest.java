package com.api.automation.tests;

import com.api.automation.utils.ConfigReader;
import org.testng.annotations.Test;

public class ConfigTest {

    @Test
    public void verifyConfigLoading() {
        System.out.println("Base URI: " + ConfigReader.get("base.uri"));
    }
}
