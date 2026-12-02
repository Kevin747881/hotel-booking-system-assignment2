package com.cjlu.hotel.model;

/**
 * Common identity fields shared by every person-like actor in the system.
 * Abstraction point: concrete subclasses decide what "role" means for them.
 */
public abstract class Person {

    protected String id;
    protected String name;
    protected String phone;

    protected Person(String id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public abstract String getRole();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
