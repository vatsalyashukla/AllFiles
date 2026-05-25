package com.epam.campus.application;

public class User {
    private String name;
    private int age;
    private String address;

    @Override
    public String toString() {
        return "User{" +
                "name='" + name + '\'' +
                ", age=" + age +
                ", address='" + address + '\'' +
                '}';
    }

    User(UserBuilder builder) {
        this.name=builder.getName();
        this.age=builder.getAge();
        this.address=builder.getAddress();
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
}
