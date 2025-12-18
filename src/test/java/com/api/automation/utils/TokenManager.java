package com.api.automation.utils;

import com.api.automation.pojos.AuthResponse;
import io.restassured.RestAssured;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class TokenManager {

    private static String token;

    public static String getToken() {
        if (token == null) {
            token = generateToken();
        }
        return token;
    }

    private static String generateToken() {

        // 🔑 Always set baseURI locally to avoid dependency issues
        RestAssured.baseURI = ConfigReader.get("base.uri");

        // 🔐 Read credentials from config (fallback safe)
        String username = ConfigReader.get("auth.username") != null
                ? ConfigReader.get("auth.username")
                : "admin";

        String password = ConfigReader.get("auth.password") != null
                ? ConfigReader.get("auth.password")
                : "password123";

        Map<String, String> payload = new HashMap<>();
        payload.put("username", username);
        payload.put("password", password);

        AuthResponse response =
                given()
                        .contentType("application/json")
                        .body(payload)
                        .when()
                        .post("/auth")
                        .then()
                        .statusCode(200)
                        .extract()
                        .as(AuthResponse.class);

        return response.getToken();
    }
}
