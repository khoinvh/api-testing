package com.khoi.api.tests;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import com.khoi.api.config.Config;
import com.khoi.api.data.TestDataFactory;
import com.khoi.api.model.Booking;
import com.khoi.api.model.CreatedBooking;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.path.xml.XmlPath;
import io.restassured.response.Response;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Epic("Restful-Booker")
@Feature("Booking CRUD")
class BookingCrudTest extends BaseTest {

    @Test
    @Tag("smoke")
    void create_booking_returns_id_and_echoes_the_booking() {
        Booking request = TestDataFactory.validBooking();

        Response response = bookings.create(request);

        response.then().statusCode(200).body(matchesJsonSchemaInClasspath("schemas/created-booking.json"));
        CreatedBooking created = response.as(CreatedBooking.class);
        cleanupLater(created.bookingid);
        assertThat(created.bookingid).isPositive();
        assertThat(created.booking).usingRecursiveComparison().isEqualTo(request);
    }

    @Test
    @Tag("smoke")
    void get_booking_returns_what_was_saved() {
        Booking request = TestDataFactory.validBooking();
        int id = givenBooking(request).bookingid;

        Response response = bookings.get(id);

        response.then().statusCode(200).body(matchesJsonSchemaInClasspath("schemas/booking.json"));
        assertThat(response.as(Booking.class)).usingRecursiveComparison().isEqualTo(request);
        assertThat(response.time()).isLessThan(Config.maxResponseMs());
    }

    @Test
    void booking_list_contains_the_new_booking() {
        int id = givenBooking().bookingid;

        Response response = bookings.getIds(Map.of());

        response.then().statusCode(200).body(matchesJsonSchemaInClasspath("schemas/booking-ids.json"));
        assertThat(response.jsonPath().getList("bookingid", Integer.class)).contains(id);
    }

    @Test
    void filter_by_name_returns_only_matching_booking() {
        Booking request = TestDataFactory.validBooking();
        int id = givenBooking(request).bookingid;

        List<Integer> ids = bookings.getIds(Map.of("firstname", request.firstname, "lastname", request.lastname))
                .then().statusCode(200).extract().jsonPath().getList("bookingid", Integer.class);

        assertThat(ids).containsExactly(id);
    }

    @Test
    void filter_by_unknown_name_returns_empty_list() {
        List<Integer> ids = bookings.getIds(Map.of("lastname", "no-such-guest-" + System.nanoTime()))
                .then().statusCode(200).extract().jsonPath().getList("bookingid", Integer.class);

        assertThat(ids).isEmpty();
    }

    @Test
    void booking_without_optional_additionalneeds_is_accepted() {
        Booking request = TestDataFactory.validBooking();
        request.additionalneeds = null;

        int id = givenBooking(request).bookingid;

        Booking saved = bookings.get(id).as(Booking.class);
        assertThat(saved.additionalneeds).isNull();
        assertThat(saved).usingRecursiveComparison().isEqualTo(request);
    }

    @Test
    void filter_by_checkout_date_includes_the_booking() {
        Booking request = TestDataFactory.validBooking();
        int id = givenBooking(request).bookingid;

        List<Integer> ids = bookings.getIds(Map.of("checkout", request.bookingdates.checkout, "lastname", request.lastname))
                .then().statusCode(200).extract().jsonPath().getList("bookingid", Integer.class);

        assertThat(ids).contains(id);
    }

    @Test
    void booking_can_be_read_as_xml() {
        Booking request = TestDataFactory.validBooking();
        int id = givenBooking(request).bookingid;

        Response response = bookings.getAsXml(id);

        response.then().statusCode(200);
        // the API labels this XML as text/html, so parse the body explicitly
        assertThat(response.asString()).startsWith("<?xml");
        assertThat(new XmlPath(response.asString()).getString("booking.lastname")).isEqualTo(request.lastname);
    }

    @Test
    void patch_with_empty_body_changes_nothing() {
        Booking original = TestDataFactory.validBooking();
        int id = givenBooking(original).bookingid;

        bookings.partialUpdate(id, Map.of(), token()).then().statusCode(200);

        assertThat(bookings.get(id).as(Booking.class)).usingRecursiveComparison().isEqualTo(original);
    }

    @Test
    void put_replaces_the_booking() {
        Booking original = TestDataFactory.validBooking();
        int id = givenBooking(original).bookingid;
        Booking replacement = TestDataFactory.validBooking();

        Response response = bookings.update(id, replacement, token());

        response.then().statusCode(200).body(matchesJsonSchemaInClasspath("schemas/booking.json"));
        assertThat(response.as(Booking.class)).usingRecursiveComparison().isEqualTo(replacement);
        assertThat(bookings.get(id).as(Booking.class)).usingRecursiveComparison().isEqualTo(replacement);
    }

    @Test
    void patch_changes_only_the_fields_sent() {
        Booking original = TestDataFactory.validBooking();
        int id = givenBooking(original).bookingid;

        Response response = bookings.partialUpdate(id, Map.of("firstname", "Patched", "totalprice", 42), token());

        Booking expected = original.copy();
        expected.firstname = "Patched";
        expected.totalprice = 42;
        response.then().statusCode(200);
        assertThat(response.as(Booking.class)).usingRecursiveComparison().isEqualTo(expected);
        assertThat(bookings.get(id).as(Booking.class)).usingRecursiveComparison().isEqualTo(expected);
    }

    @Test
    void deleted_booking_can_no_longer_be_fetched() {
        int id = givenBooking().bookingid;

        Response delete = bookings.delete(id, token());

        // Restful-Booker answers DELETE with 201 Created (see docs/bug-reports.md, BUG-08)
        assertThat(delete.statusCode()).isBetween(200, 204);
        bookings.get(id).then().statusCode(404);
    }
}
