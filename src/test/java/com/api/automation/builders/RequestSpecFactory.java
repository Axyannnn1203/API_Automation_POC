package com.api.automation.builders;

import com.api.automation.utils.ConfigReader;
import com.api.automation.utils.TokenManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class RequestSpecFactory {

    public static RequestSpecification getRequestSpec() {

        return new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("base.uri"))
                .setContentType(ContentType.JSON)
                .addHeader("Cookie", "token=" + TokenManager.getToken())
                .build();
    }
}
