package com.cjlu.hotel.service;

import com.cjlu.hotel.exception.InvalidInputException;
import com.cjlu.hotel.model.Staff;
import com.cjlu.hotel.dao.StaffDao;

public class AuthService {

    private final StaffDao staffDao;

    public AuthService(StaffDao staffDao) {
        this.staffDao = staffDao;
    }

    public Staff login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new InvalidInputException("Enter both username and password.");
        }
        Staff staff = staffDao.findByUsername(username.trim())
                .orElseThrow(() -> new InvalidInputException("Unknown username or password."));
        if (!staff.matchesCredentials(username.trim(), password)) {
            throw new InvalidInputException("Unknown username or password.");
        }
        return staff;
    }
}
