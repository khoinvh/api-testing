package com.khoi.api.tests;

import static org.assertj.core.api.Assertions.assertThat;

import com.khoi.api.client.Specs;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import java.util.Map;
import org.junit.jupiter.api.Test;

@Epic("Restful-Booker")
@Feature("HTTP contract")
class HttpContractTest extends BaseTest {

    @Test
    void json_responses_declare_utf8_charset() {
        Response response = bookings.getIds(Map.of());

        assertThat(response.contentType()).isEqualToIgnoringWhitespace("application/json;charset=utf-8");
    }

    @Test
    void ping_supports_head_requests() {
        Response response = RestAssured.given().spec(Specs.json()).head("/ping");

        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.asString()).isEmpty();
    }
}
