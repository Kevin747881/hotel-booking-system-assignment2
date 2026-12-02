package com.cjlu.hotel;

import com.cjlu.hotel.exception.InvalidInputException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class AuthServiceTest {

    @Test
    public void loginRejectsIncorrectPassword() {
        TestApplication.Fixture fixture = TestApplication.create();
        InvalidInputException error = assertThrows(InvalidInputException.class,
                () -> fixture.context().authService().login("admin", "wrong-password"));
        assertEquals("Unknown username or password.", error.getMessage());
    }
}
