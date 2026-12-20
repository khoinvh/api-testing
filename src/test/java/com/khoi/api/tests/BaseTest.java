package com.khoi.api.tests;

import com.khoi.api.client.AuthClient;
import com.khoi.api.client.BookingClient;
import com.khoi.api.data.TestDataFactory;
import com.khoi.api.model.Booking;
import com.khoi.api.model.CreatedBooking;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.AfterEach;

/** Gives each test its own data and deletes it afterwards, so tests are independent and can run in parallel. */
abstract class BaseTest {

    protected final AuthClient auth = new AuthClient();
    protected final BookingClient bookings = new BookingClient();
    private final List<Integer> created = new ArrayList<>();
    private String token;

    /** Valid auth token, fetched once per test. */
    protected String token() {
        if (token == null) {
            token = auth.newToken();
        }
        return token;
    }

    /** Creates a booking through the API and registers it for cleanup. */
    protected CreatedBooking givenBooking(Booking body) {
        CreatedBooking result = bookings.create(body).then().statusCode(200)
                .extract().as(CreatedBooking.class);
        created.add(result.bookingid);
        return result;
    }

    protected CreatedBooking givenBooking() {
        return givenBooking(TestDataFactory.validBooking());
    }

    /** For bookings created directly in a test (e.g. bug-documenting tests). */
    protected void cleanupLater(int bookingId) {
        created.add(bookingId);
    }

    @AfterEach
    void deleteCreatedBookings() {
        for (Integer id : created) {
            bookings.delete(id, token()); // best effort: already-deleted ids are fine
        }
        created.clear();
    }
}
