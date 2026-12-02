package com.cjlu.hotel.dao;

import com.cjlu.hotel.model.Booking;

import java.time.LocalDate;

public interface BookingDao extends Repository<Booking> {
    boolean hasOverlappingActiveBooking(String roomId, LocalDate checkIn, LocalDate checkOut);
}
