package com.api.automation.tests.auth;

import com.api.automation.base.BaseTest;
import com.api.automation.utils.TokenManager;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AuthTest extends BaseTest {

    @Test
    public void verifyTokenGeneration() {
        String token = TokenManager.getToken();
        System.out.println("Generated Token: " + token);
        Assert.assertNotNull(token, "Token should not be null");
    }
}
