package com.khoi.api.client;

import static io.restassured.RestAssured.given;

import com.khoi.api.config.Config;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

/** One method per endpoint. A null token means "send the request without auth". */
public class BookingClient {

    private RequestSpecification req(String token) {
        RequestSpecification spec = given().spec(Specs.json());
        return token == null ? spec : spec.cookie("token", token);
    }

    @Step("GET /booking {query}")
    public Response getIds(Map<String, ?> query) {
        return req(null).queryParams(query).get("/booking");
    }

    @Step("GET /booking/{id}")
    public Response get(Object id) {
        return req(null).get("/booking/{id}", id);
    }

    @Step("GET /booking/{id} as XML")
    public Response getAsXml(Object id) {
        return given()
                .baseUri(Config.baseUrl())
                .accept("application/xml")
                .filter(new AllureRestAssured())
                .get("/booking/{id}", id);
    }

    @Step("POST /booking")
    public Response create(Object body) {
        return req(null).body(body).post("/booking");
    }

    @Step("PUT /booking/{id}")
    public Response update(Object id, Object body, String token) {
        return req(token).body(body).put("/booking/{id}", id);
    }

    @Step("PATCH /booking/{id}")
    public Response partialUpdate(Object id, Object body, String token) {
        return req(token).body(body).patch("/booking/{id}", id);
    }

    @Step("DELETE /booking/{id}")
    public Response delete(Object id, String token) {
        return req(token).delete("/booking/{id}", id);
    }
}
