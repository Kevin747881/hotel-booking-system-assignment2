package com.cjlu.hotel;

import com.cjlu.hotel.exception.InvalidInputException;
import com.cjlu.hotel.model.Guest;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class GuestServiceTest {

    @Test
    public void duplicatePassportNumberAndSearchByPhoneAreHandled() {
        TestApplication.Fixture fixture = TestApplication.create();
        fixture.context().guestService().registerGuest(
                "Grace Hopper", "555-0199", "PASS-900", "grace@example.com");

        assertThrows(InvalidInputException.class, () -> fixture.context().guestService().registerGuest(
                "Duplicate Guest", "555-0200", "PASS-900", "duplicate@example.com"));

        List<Guest> matches = fixture.context().guestService().search("555-0199");
        assertEquals(1, matches.size());
        assertEquals("Grace Hopper", matches.get(0).getName());
    }
}
