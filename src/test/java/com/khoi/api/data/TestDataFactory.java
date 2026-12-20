package com.khoi.api.data;

import com.khoi.api.model.Booking;
import com.khoi.api.model.BookingDates;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;
import net.datafaker.Faker;

/** Random but valid test data, so tests never collide with each other or with other users of the API. */
public final class TestDataFactory {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);

    private TestDataFactory() {
    }

    public static Booking validBooking() {
        LocalDate checkin = LocalDate.now().plusDays(FAKER.number().numberBetween(10, 300));
        Booking b = new Booking();
        b.firstname = FAKER.name().firstName();
        // unique last name lets us find exactly this booking with the name filter
        b.lastname = FAKER.name().lastName() + "-" + UUID.randomUUID().toString().substring(0, 8);
        b.totalprice = FAKER.number().numberBetween(50, 1000);
        b.depositpaid = FAKER.bool().bool();
        b.bookingdates = new BookingDates(checkin.toString(),
                checkin.plusDays(FAKER.number().numberBetween(1, 14)).toString());
        b.additionalneeds = FAKER.options().option("Breakfast", "Late checkout", "Airport transfer");
        return b;
    }
}
