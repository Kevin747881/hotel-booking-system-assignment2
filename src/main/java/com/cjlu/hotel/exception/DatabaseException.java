package com.cjlu.hotel.exception;

public class DatabaseException extends HotelException {
    public DatabaseException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }
}
