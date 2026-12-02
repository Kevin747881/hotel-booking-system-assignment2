package com.cjlu.hotel;

import com.cjlu.hotel.dao.GuestDao;
import com.cjlu.hotel.dao.JdbcGuestDao;
import com.cjlu.hotel.model.Guest;
import com.cjlu.hotel.model.Room;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DatabaseIntegrationTest {

    @Test
    public void schemaSeedsStaffRoomsAndPersistsGuestAcrossDaoConnections() {
        TestApplication.Fixture fixture = TestApplication.create();
        assertEquals("S-001", fixture.context().authService().login("admin", "admin123").getId());
        List<Room> seededRooms = fixture.context().roomService().listRooms();
        assertEquals(6, seededRooms.size());

        Guest created = fixture.context().guestService().registerGuest(
                "Ada Lovelace", "+44 20 1234", "P-1001", "ada@example.com");
        GuestDao independentDao = new JdbcGuestDao(fixture.database());
        Optional<Guest> loaded = independentDao.findById(created.getId());

        assertTrue(loaded.isPresent());
        assertEquals("Ada Lovelace", loaded.orElseThrow().getName());
    }

    @Test
    public void updatingAndDeletingGuestUsesPreparedJdbcPaths() {
        TestApplication.Fixture fixture = TestApplication.create();
        Guest guest = fixture.context().guestService().registerGuest(
                "Temp Guest", "555-0100", "TEMP-1", "temp@example.com");

        fixture.context().guestService().updateGuest(
                guest.getId(), "Updated Guest", "555-0101", "TEMP-2", "updated@example.com");
        Guest reloaded = fixture.context().guestService().findGuest(guest.getId());
        assertEquals("Updated Guest", reloaded.getName());
        assertEquals("TEMP-2", reloaded.getIdNumber());

        GuestDao independentDao = new JdbcGuestDao(fixture.database());
        independentDao.delete(guest.getId());
        assertFalse(independentDao.findById(guest.getId()).isPresent());
    }
}
