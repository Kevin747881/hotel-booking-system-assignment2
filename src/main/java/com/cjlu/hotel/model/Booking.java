package com.cjlu.hotel.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking {

    private final String bookingId;
    private final String guestId;
    private final String roomId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private BookingStatus status;

    public Booking(String bookingId, String guestId, String roomId, LocalDate checkIn,
            LocalDate checkOut, BookingStatus status) {
        this.bookingId = bookingId;
        this.guestId = guestId;
        this.roomId = roomId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.status = status;
    }

    public long nights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean overlaps(LocalDate otherCheckIn, LocalDate otherCheckOut) {
        return checkIn.isBefore(otherCheckOut) && otherCheckIn.isBefore(checkOut);
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getGuestId() {
        return guestId;
    }

    public String getRoomId() {
        return roomId;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("%-8s guest=%-8s room=%-8s %s -> %s  [%s]", bookingId, guestId, roomId,
                checkIn, checkOut, status);
    }
}
