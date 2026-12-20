package com.khoi.api.client;

import static io.restassured.RestAssured.given;

import com.khoi.api.config.Config;
import com.khoi.api.model.AuthRequest;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public class AuthClient {

    @Step("POST /auth")
    public Response createToken(Object body) {
        return given().spec(Specs.json()).body(body).post("/auth");
    }

    /**
     * A fresh, valid token for the configured user.
     * Not cached globally on purpose: the shared demo server resets periodically and invalidates old tokens.
     * BaseTest caches one token per test instead.
     */
    public String newToken() {
        Response r = createToken(new AuthRequest(Config.username(), Config.password()));
        String token = r.jsonPath().getString("token");
        if (r.statusCode() != 200 || token == null) {
            throw new IllegalStateException("Could not get auth token: HTTP " + r.statusCode() + " " + r.asString());
        }
        return token;
    }
}
