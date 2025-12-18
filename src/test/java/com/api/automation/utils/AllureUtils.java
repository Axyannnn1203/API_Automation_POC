package com.api.automation.utils;

import io.qameta.allure.Allure;

public class AllureUtils {

    public static void attachRequest(String body) {
        Allure.addAttachment("Request Body", "application/json", body);
    }

    public static void attachResponse(String body) {
        Allure.addAttachment("Response Body", "application/json", body);
    }

    public static void attachText(String name, String content) {
        Allure.addAttachment(name, content);
    }
}
