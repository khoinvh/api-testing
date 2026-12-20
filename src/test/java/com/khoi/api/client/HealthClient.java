package com.khoi.api.client;

import static io.restassured.RestAssured.given;

import io.qameta.allure.Step;
import io.restassured.response.Response;

public class HealthClient {

    @Step("GET /ping")
    public Response ping() {
        return given().spec(Specs.json()).get("/ping");
    }
}
