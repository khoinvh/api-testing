package com.khoi.api.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import com.khoi.api.client.AuthClient;
import com.khoi.api.config.Config;
import com.khoi.api.model.AuthRequest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

@Epic("Restful-Booker")
@Feature("Auth")
class AuthTest {

    private final AuthClient auth = new AuthClient();

    @Test
    void valid_credentials_return_a_token() {
        Response response = auth.createToken(new AuthRequest(Config.username(), Config.password()));

        response.then().statusCode(200).body(matchesJsonSchemaInClasspath("schemas/auth-token.json"));
        assertThat(response.jsonPath().getString("token")).isNotBlank();
    }

    @Test
    void each_login_returns_a_different_token() {
        AuthRequest creds = new AuthRequest(Config.username(), Config.password());

        String first = auth.createToken(creds).jsonPath().getString("token");
        String second = auth.createToken(creds).jsonPath().getString("token");

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void wrong_password_does_not_return_a_token() {
        Response response = auth.createToken(new AuthRequest(Config.username(), "wrong-password"));

        assertThat(response.jsonPath().getString("token")).isNull();
        assertThat(response.jsonPath().getString("reason")).isEqualTo("Bad credentials");
    }

    @Test
    void unknown_username_does_not_return_a_token() {
        Response response = auth.createToken(new AuthRequest("no-such-user", Config.password()));

        assertThat(response.jsonPath().getString("token")).isNull();
    }

    @Test
    void auth_response_is_json() {
        Response response = auth.createToken(new AuthRequest(Config.username(), Config.password()));

        assertThat(response.contentType()).startsWith("application/json");
    }

    @Test
    void empty_body_does_not_return_a_token() {
        Response response = auth.createToken("{}");

        assertThat(response.jsonPath().getString("token")).isNull();
    }
}
