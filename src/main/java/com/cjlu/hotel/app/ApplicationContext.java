package com.cjlu.hotel.app;

import com.cjlu.hotel.dao.BookingDao;
import com.cjlu.hotel.dao.GuestDao;
import com.cjlu.hotel.dao.InvoiceDao;
import com.cjlu.hotel.dao.JdbcBookingDao;
import com.cjlu.hotel.dao.JdbcGuestDao;
import com.cjlu.hotel.dao.JdbcInvoiceDao;
import com.cjlu.hotel.dao.JdbcRoomDao;
import com.cjlu.hotel.dao.JdbcStaffDao;
import com.cjlu.hotel.dao.RoomDao;
import com.cjlu.hotel.dao.StaffDao;
import com.cjlu.hotel.database.DatabaseManager;
import com.cjlu.hotel.database.SchemaInitializer;
import com.cjlu.hotel.observer.HotelEventBus;
import com.cjlu.hotel.service.AuthService;
import com.cjlu.hotel.service.BookingService;
import com.cjlu.hotel.service.GuestService;
import com.cjlu.hotel.service.ReportService;
import com.cjlu.hotel.service.RoomService;

public final class ApplicationContext {

    private final HotelEventBus eventBus;
    private final AuthService authService;
    private final GuestService guestService;
    private final RoomService roomService;
    private final BookingService bookingService;
    private final ReportService reportService;

    public ApplicationContext(DatabaseManager database) {
        new SchemaInitializer(database).initialize();

        StaffDao staffDao = new JdbcStaffDao(database);
        GuestDao guestDao = new JdbcGuestDao(database);
        RoomDao roomDao = new JdbcRoomDao(database);
        BookingDao bookingDao = new JdbcBookingDao(database);
        InvoiceDao invoiceDao = new JdbcInvoiceDao(database);

        eventBus = new HotelEventBus();
        authService = new AuthService(staffDao);
        guestService = new GuestService(guestDao, eventBus);
        roomService = new RoomService(roomDao, eventBus);
        bookingService = new BookingService(bookingDao, roomDao, guestDao, invoiceDao, database, eventBus);
        reportService = new ReportService(roomDao, invoiceDao, bookingDao);
    }

    public static ApplicationContext create() {
        return new ApplicationContext(DatabaseManager.getInstance());
    }

    public HotelEventBus eventBus() {
        return eventBus;
    }

    public AuthService authService() {
        return authService;
    }

    public GuestService guestService() {
        return guestService;
    }

    public RoomService roomService() {
        return roomService;
    }

    public BookingService bookingService() {
        return bookingService;
    }

    public ReportService reportService() {
        return reportService;
    }
}
