package com.epam.campus.application;

public class UserBuilder {
    private String name;
    private int age;
    private String address;

    public UserBuilder(String name) {
        if (name == null||name.trim().isEmpty()) {
            throw new IllegalArgumentException("name is null or empty");
        }
        this.name = name;
    }
    public UserBuilder setAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("age is negative");
        }
        this.age = age;
        return this;
    }
    public UserBuilder setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("address is null or empty");
        }
        this.address = address;
        return this;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getAddress() {
        return address;
    }
    public User build() {
        return new User(this);
    }
}
