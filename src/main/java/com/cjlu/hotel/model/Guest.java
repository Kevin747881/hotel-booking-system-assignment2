package com.cjlu.hotel.model;

public class Guest extends Person {

    private String idNumber;
    private String email;

    public Guest(String id, String name, String phone, String idNumber, String email) {
        super(id, name, phone);
        this.idNumber = idNumber;
        this.email = email;
    }

    @Override
    public String getRole() {
        return "GUEST";
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return String.format("%-8s %-18s %-14s %-12s %s", id, name, phone, idNumber, email);
    }
}
