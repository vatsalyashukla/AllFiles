package com.epam.campus;

import com.epam.campus.application.User;
import com.epam.campus.application.UserBuilder;

/**
 * This class acts as an entry point for the
 * application and is also responsible for demonstrating
 * the working of the application
 */
public class EntryPoint {
    public static void main(String[] args) {
        String name ="Ram";
        int age =19;
        String address="Hyderabad";
        User user =new UserBuilder(name).setAge(age).setAddress(address).build();
        System.out.println(user);
    }
}
