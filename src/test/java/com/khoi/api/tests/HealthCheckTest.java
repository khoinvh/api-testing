package com.khoi.api.tests;

import static org.assertj.core.api.Assertions.assertThat;

import com.khoi.api.client.HealthClient;
import com.khoi.api.config.Config;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Epic("Restful-Booker")
@Feature("Health check")
@Tag("smoke")
class HealthCheckTest {

    private final HealthClient health = new HealthClient();

    @Test
    void ping_reports_the_service_is_up() {
        Response response = health.ping();

        // Restful-Booker answers /ping with 201 Created (documented behaviour).
        assertThat(response.statusCode()).isEqualTo(201);
        assertThat(response.time()).isLessThan(Config.maxResponseMs());
    }
}
