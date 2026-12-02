package com.cjlu.hotel.dao;

import com.cjlu.hotel.model.Staff;

import java.util.Optional;

public interface StaffDao extends Repository<Staff> {
    Optional<Staff> findByUsername(String username);
}
