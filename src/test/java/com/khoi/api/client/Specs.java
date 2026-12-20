package com.khoi.api.client;

import com.khoi.api.config.Config;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.LogConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/** Shared request setup: base URL, JSON headers, Allure attachments, logging only on failure. */
public final class Specs {

    static {
        RestAssured.config = RestAssured.config().logConfig(
                LogConfig.logConfig()
                        .enableLoggingOfRequestAndResponseIfValidationFails(LogDetail.ALL)
                        .blacklistHeader("Cookie", "Authorization", "Set-Cookie"));
    }

    private Specs() {
    }

    public static RequestSpecification json() {
        return new RequestSpecBuilder()
                .setBaseUri(Config.baseUrl())
                .setContentType(ContentType.JSON)
                .setAccept("application/json") // exact value: Restful-Booker answers 418 to the multi-type default
                .addFilter(new AllureRestAssured())
                .build();
    }
}
