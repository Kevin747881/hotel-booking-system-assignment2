package com.cjlu.hotel.database;

import java.sql.SQLException;

@FunctionalInterface
public interface TransactionWork<T> {
    T execute() throws SQLException;
}
