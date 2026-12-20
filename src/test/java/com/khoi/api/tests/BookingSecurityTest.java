package com.khoi.api.tests;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import com.khoi.api.client.Specs;
import com.khoi.api.config.Config;
import com.khoi.api.data.TestDataFactory;
import com.khoi.api.model.Booking;
import com.khoi.api.model.CreatedBooking;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@Epic("Restful-Booker")
@Feature("Booking authorization")
class BookingSecurityTest extends BaseTest {

    @ParameterizedTest(name = "PUT with token [{0}] is rejected")
    @NullSource
    @ValueSource(strings = {"", "invalid-token", "' OR '1'='1"})
    void put_without_a_valid_token_is_forbidden(String token) {
        int id = givenBooking().bookingid;

        bookings.update(id, TestDataFactory.validBooking(), token).then().statusCode(403);
        assertUnchanged(id);
    }

    @ParameterizedTest(name = "PATCH with token [{0}] is rejected")
    @NullSource
    @ValueSource(strings = {"", "invalid-token"})
    void patch_without_a_valid_token_is_forbidden(String token) {
        int id = givenBooking().bookingid;

        bookings.partialUpdate(id, Map.of("firstname", "Hacker"), token).then().statusCode(403);
        assertUnchanged(id);
    }

    @ParameterizedTest(name = "DELETE with token [{0}] is rejected")
    @NullSource
    @ValueSource(strings = {"", "invalid-token", "' OR '1'='1"})
    void delete_without_a_valid_token_is_forbidden(String token) {
        int id = givenBooking().bookingid;

        bookings.delete(id, token).then().statusCode(403);
        bookings.get(id).then().statusCode(200);
    }

    @Test
    void basic_auth_header_is_accepted_as_an_alternative_to_the_token() {
        Booking original = TestDataFactory.validBooking();
        int id = givenBooking(original).bookingid;
        Booking replacement = TestDataFactory.validBooking();

        Booking saved = given()
                .spec(Specs.json())
                .auth().preemptive().basic(Config.username(), Config.password())
                .body(replacement)
                .put("/booking/{id}", id)
                .then().statusCode(200).extract().as(Booking.class);

        assertThat(saved).usingRecursiveComparison().isEqualTo(replacement);
    }

    /** Booking as created, to prove a rejected request changed nothing. */
    private final Map<Integer, Booking> snapshots = new HashMap<>();

    @Override
    protected CreatedBooking givenBooking(Booking body) {
        CreatedBooking created = super.givenBooking(body);
        snapshots.put(created.bookingid, created.booking);
        return created;
    }

    private void assertUnchanged(int id) {
        Booking now = bookings.get(id).then().statusCode(200).extract().as(Booking.class);
        assertThat(now).usingRecursiveComparison().isEqualTo(snapshots.get(id));
    }
}
