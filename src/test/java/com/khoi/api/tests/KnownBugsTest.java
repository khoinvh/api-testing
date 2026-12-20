package com.khoi.api.tests;

import static org.assertj.core.api.Assertions.assertThat;

import com.khoi.api.config.Config;
import com.khoi.api.data.TestDataFactory;
import com.khoi.api.model.AuthRequest;
import com.khoi.api.model.Booking;
import com.khoi.api.model.BookingDates;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.restassured.response.Response;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Each test asserts the CORRECT behaviour, so it fails while the bug is open.
 * Details and evidence: docs/bug-reports.md
 *
 * - @Tag("open-bug"): 5 headline bugs, part of the normal run, so the report shows real failures
 *   (about 10% of the suite).
 * - @Tag("known-bug"): the rest, skipped in the normal run.
 * Run every bug test: ./mvnw test -Pknown-bugs
 */
@Epic("Restful-Booker")
@Feature("Known bugs")
class KnownBugsTest extends BaseTest {

    @Tag("known-bug")
    @Issue("BUG-01")
    @ParameterizedTest(name = "missing \"{0}\" returns 400, not 500")
    @ValueSource(strings = {"firstname", "lastname", "totalprice", "depositpaid", "bookingdates"})
    void missing_required_field_returns_400(String field) {
        Map<String, Object> body = new HashMap<>(Map.of(
                "firstname", "Jim", "lastname", "Brown", "totalprice", 100, "depositpaid", true,
                "bookingdates", Map.of("checkin", "2027-01-01", "checkout", "2027-01-05")));
        body.remove(field);

        expect400(bookings.create(body));
    }

    @Tag("open-bug")
    @Issue("BUG-02")
    @Test
    void checkout_before_checkin_is_rejected() {
        Booking b = TestDataFactory.validBooking();
        b.bookingdates = new BookingDates("2027-01-10", "2027-01-05");

        expect400(bookings.create(b));
    }

    @Tag("known-bug")
    @Issue("BUG-03")
    @Test
    void negative_price_is_rejected() {
        Booking b = TestDataFactory.validBooking();
        b.totalprice = -5;

        expect400(bookings.create(b));
    }

    @Tag("open-bug")
    @Issue("BUG-04")
    @Test
    void invalid_date_is_rejected() {
        Booking b = TestDataFactory.validBooking();
        b.bookingdates = new BookingDates("not-a-date", "2027-01-05");

        expect400(bookings.create(b));
    }

    @Tag("open-bug")
    @Issue("BUG-05")
    @Test
    void non_numeric_price_is_rejected() {
        Map<String, Object> body = Map.of("firstname", "Jim", "lastname", "Brown", "totalprice", "abc",
                "depositpaid", true, "bookingdates", Map.of("checkin", "2027-01-01", "checkout", "2027-01-05"));

        expect400(bookings.create(body));
    }

    @Tag("known-bug")
    @Issue("BUG-06")
    @Test
    void empty_first_name_is_rejected() {
        Booking b = TestDataFactory.validBooking();
        b.firstname = "";

        expect400(bookings.create(b));
    }

    @Tag("open-bug")
    @Issue("BUG-07")
    @Test
    void wrong_credentials_return_401() {
        Response response = auth.createToken(new AuthRequest(Config.username(), "wrong-password"));

        assertThat(response.statusCode()).isEqualTo(401);
    }

    @Tag("known-bug")
    @Issue("BUG-08")
    @Test
    void delete_returns_200_or_204_and_second_delete_returns_404() {
        int id = givenBooking().bookingid;

        assertThat(bookings.delete(id, token()).statusCode()).isIn(200, 204);
        assertThat(bookings.delete(id, token()).statusCode()).isEqualTo(404);
    }

    @Tag("open-bug")
    @Issue("BUG-09")
    @Test
    void put_without_optional_field_clears_it() {
        Booking original = TestDataFactory.validBooking();
        original.additionalneeds = "Breakfast";
        int id = givenBooking(original).bookingid;
        Booking replacement = TestDataFactory.validBooking();
        replacement.additionalneeds = null; // full replacement without the optional field

        bookings.update(id, replacement, token()).then().statusCode(200);

        assertThat(bookings.get(id).as(Booking.class).additionalneeds).isNull();
    }

    @Tag("known-bug")
    @Issue("BUG-10")
    @Test
    void create_returns_201_created() {
        Response response = bookings.create(TestDataFactory.validBooking());
        if (response.statusCode() < 300) {
            cleanupLater(response.jsonPath().getInt("bookingid"));
        }

        assertThat(response.statusCode()).isEqualTo(201);
    }

    private void expect400(Response response) {
        if (response.statusCode() == 200) {
            cleanupLater(response.jsonPath().getInt("bookingid")); // bug accepted it: still clean up
        }
        assertThat(response.statusCode()).as("status code").isEqualTo(400);
    }
}
