package com.cjlu.hotel.exception;

/**
 * Base class for every expected error condition in this application.
 * Kept unchecked so service methods stay readable; the CUI layer catches
 * this single type around each menu action instead of a long throws list.
 */
public class HotelException extends RuntimeException {
    public HotelException(String message) {
        super(message);
    }
}
