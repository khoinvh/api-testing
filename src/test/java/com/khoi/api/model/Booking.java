package com.khoi.api.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Booking {
    public String firstname;
    public String lastname;
    public Integer totalprice;
    public Boolean depositpaid;
    public BookingDates bookingdates;
    public String additionalneeds;

    public Booking copy() {
        Booking b = new Booking();
        b.firstname = firstname;
        b.lastname = lastname;
        b.totalprice = totalprice;
        b.depositpaid = depositpaid;
        b.bookingdates = bookingdates == null ? null : new BookingDates(bookingdates.checkin, bookingdates.checkout);
        b.additionalneeds = additionalneeds;
        return b;
    }
}
