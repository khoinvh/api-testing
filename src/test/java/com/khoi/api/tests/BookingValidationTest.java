package com.khoi.api.tests;

import static org.assertj.core.api.Assertions.assertThat;

import com.khoi.api.data.TestDataFactory;
import com.khoi.api.model.Booking;
import com.khoi.api.model.BookingDates;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Input handling that the API gets right today. Open defects live in KnownBugsTest. */
@Epic("Restful-Booker")
@Feature("Booking validation")
class BookingValidationTest extends BaseTest {

    @ParameterizedTest(name = "GET /booking/{0} returns 404")
    @ValueSource(strings = {"999999999", "0", "-1", "abc"})
    void unknown_booking_id_returns_404(String id) {
        bookings.get(id).then().statusCode(404);
    }

    @Test
    void malformed_json_is_rejected_with_400() {
        bookings.create("{\"firstname\":").then().statusCode(400);
    }

    @Test
    void put_with_partial_body_is_rejected_with_400() {
        int id = givenBooking().bookingid;

        bookings.update(id, "{\"firstname\":\"OnlyName\"}", token()).then().statusCode(400);
    }

    @Test
    void unicode_and_special_characters_are_stored_unchanged() {
        Booking request = TestDataFactory.validBooking();
        request.firstname = "Nguyễn Ñoël 李";
        request.additionalneeds = "<b>vegan</b> & \"no nuts\"";

        int id = givenBooking(request).bookingid;

        assertThat(bookings.get(id).as(Booking.class)).usingRecursiveComparison().isEqualTo(request);
    }

    @Test
    void long_names_are_stored_unchanged() {
        Booking request = TestDataFactory.validBooking();
        request.firstname = "A".repeat(255);

        int id = givenBooking(request).bookingid;

        assertThat(bookings.get(id).as(Booking.class).firstname).hasSize(255);
    }

    @ParameterizedTest(name = "name \"{0}\" is stored unchanged")
    @ValueSource(strings = {"O'Brien", "Anne-Marie"})
    void names_with_apostrophe_or_hyphen_are_stored_unchanged(String name) {
        Booking request = TestDataFactory.validBooking();
        request.lastname = name + "-" + System.nanoTime();

        int id = givenBooking(request).bookingid;

        assertThat(bookings.get(id).as(Booking.class).lastname).isEqualTo(request.lastname);
    }

    @Test
    void max_int_price_is_stored_exactly() {
        Booking request = TestDataFactory.validBooking();
        request.totalprice = Integer.MAX_VALUE;

        int id = givenBooking(request).bookingid;

        assertThat(bookings.get(id).as(Booking.class).totalprice).isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    void deposit_not_paid_is_stored_as_false() {
        Booking request = TestDataFactory.validBooking();
        request.depositpaid = false;

        int id = givenBooking(request).bookingid;

        assertThat(bookings.get(id).as(Booking.class).depositpaid).isFalse();
    }

    @Test
    void zero_price_is_accepted() {
        Booking request = TestDataFactory.validBooking();
        request.totalprice = 0;

        Response response = bookings.create(request);

        response.then().statusCode(200);
        cleanupLater(response.jsonPath().getInt("bookingid"));
    }

    @Test
    void same_day_checkin_and_checkout_is_accepted() {
        Booking request = TestDataFactory.validBooking();
        request.bookingdates = new BookingDates("2027-06-01", "2027-06-01");

        int id = givenBooking(request).bookingid;

        assertThat(bookings.get(id).as(Booking.class).bookingdates.checkout).isEqualTo("2027-06-01");
    }
}
