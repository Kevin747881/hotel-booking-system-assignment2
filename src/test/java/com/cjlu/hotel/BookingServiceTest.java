package com.cjlu.hotel;

import com.cjlu.hotel.exception.InvalidInputException;
import com.cjlu.hotel.exception.RoomNotAvailableException;
import com.cjlu.hotel.model.Booking;
import com.cjlu.hotel.model.BookingStatus;
import com.cjlu.hotel.model.Guest;
import com.cjlu.hotel.model.Invoice;
import com.cjlu.hotel.model.Room;
import com.cjlu.hotel.model.RoomStatus;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class BookingServiceTest {

    private TestApplication.Fixture fixture;
    private Guest guest;
    private Room room;

    @Before
    public void setUp() {
        fixture = TestApplication.create();
        guest = fixture.context().guestService().registerGuest(
                "Test Guest", "555-0300", "BOOK-100", "booking@example.com");
        room = fixture.context().roomService().listRooms().get(0);
    }

    @Test
    public void allowsAdjacentStayWhenCheckInEqualsExistingCheckOut() {
        LocalDate firstCheckIn = LocalDate.now().plusDays(1);
        LocalDate firstCheckOut = LocalDate.now().plusDays(3);
        fixture.context().bookingService().createBooking(
                guest.getId(), room.getRoomId(), firstCheckIn, firstCheckOut);

        Booking adjacent = fixture.context().bookingService().createBooking(
                guest.getId(), room.getRoomId(), firstCheckOut, firstCheckOut.plusDays(2));

        assertEquals(firstCheckOut, adjacent.getCheckIn());
        assertEquals(2, fixture.context().bookingService().listBookings().size());
    }

    @Test
    public void rejectsOverlappingBookingForSameRoom() {
        LocalDate checkIn = LocalDate.now().plusDays(1);
        fixture.context().bookingService().createBooking(
                guest.getId(), room.getRoomId(), checkIn, checkIn.plusDays(4));

        assertThrows(RoomNotAvailableException.class, () ->
                fixture.context().bookingService().createBooking(
                        guest.getId(), room.getRoomId(), checkIn.plusDays(1), checkIn.plusDays(2)));
    }

    @Test
    public void rejectsLatePortionOverlapWhenExistingStayEndsInsideNewRange() {
        LocalDate checkIn = LocalDate.now().plusDays(1);
        fixture.context().bookingService().createBooking(
                guest.getId(), room.getRoomId(), checkIn, checkIn.plusDays(4));

        assertThrows(RoomNotAvailableException.class, () ->
                fixture.context().bookingService().createBooking(
                        guest.getId(), room.getRoomId(), checkIn.plusDays(2), checkIn.plusDays(6)));
    }

    @Test
    public void checkoutCalculatesChargeAndReleasesRoom() {
        LocalDate checkIn = LocalDate.now().plusDays(1);
        Booking booking = fixture.context().bookingService().createBooking(
                guest.getId(), room.getRoomId(), checkIn, checkIn.plusDays(2));
        fixture.context().bookingService().checkIn(booking.getBookingId());
        Invoice invoice = fixture.context().bookingService().checkOut(booking.getBookingId());

        assertEquals(160.0, invoice.getRoomCharge(), 0.001);
        assertEquals(8.0, invoice.getServiceCharge(), 0.001);
        assertEquals(16.8, invoice.getTaxAmount(), 0.001);
        assertEquals(184.8, invoice.calculateAmount(), 0.001);
        assertEquals(BookingStatus.CHECKED_OUT,
                fixture.context().bookingService().listBookings().get(0).getStatus());
        assertEquals(RoomStatus.AVAILABLE,
                fixture.context().roomService().findRoom(room.getRoomId()).getStatus());
    }

    @Test
    public void rejectsInvalidDateRangeBeforeWritingToDatabase() {
        LocalDate day = LocalDate.now().plusDays(2);
        assertThrows(InvalidInputException.class, () ->
                fixture.context().bookingService().createBooking(
                        guest.getId(), room.getRoomId(), day, day));
        assertTrue(fixture.context().bookingService().listBookings().isEmpty());
    }

    @Test
    public void maintenanceRoomIsExcludedFromAvailability() {
        fixture.context().roomService().setMaintenance(room.getRoomId(), true);
        LocalDate checkIn = LocalDate.now().plusDays(1);
        boolean stillAvailable = fixture.context().bookingService()
                .findAvailableRooms(checkIn, checkIn.plusDays(2), null).stream()
                .anyMatch(candidate -> candidate.getRoomId().equals(room.getRoomId()));

        assertFalse(stillAvailable);
    }
}
