package com.cjlu.hotel.model;

/**
 * Anything that can produce a final monetary amount.
 */
public interface Payable {
    double calculateAmount();
}
