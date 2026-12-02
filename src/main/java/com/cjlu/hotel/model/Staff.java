package com.cjlu.hotel.model;

public class Staff extends Person {

    private String username;
    private String password;

    public Staff(String id, String name, String phone, String username, String password) {
        super(id, name, phone);
        this.username = username;
        this.password = password;
    }

    @Override
    public String getRole() {
        return "STAFF";
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean matchesCredentials(String username, String password) {
        return this.username.equalsIgnoreCase(username) && this.password.equals(password);
    }
}
