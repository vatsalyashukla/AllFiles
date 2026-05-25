package com.epam.campus;

import java.util.ArrayList;

/**
 * Service class that handles user-related business logic.
 */
public class UserService implements UserManager {

    private UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        if (userRepository == null) {
            throw new NullPointerException("UserRepository cannot be null");
        }
        this.userRepository = userRepository;
    }

    @Override
    public void addUser(User user) {
        userRepository.addUser(user);
        System.out.println("User added");
    }

    @Override
    public void removeUser(User user) {
        userRepository.removeUser(user);
        System.out.println("User removed");
    }

    @Override
    public void getAllUsers() {
        userRepository.getUserList().forEach(System.out::println);
    }

    @Override
    public void removeAllUsers() {
        userRepository = new UserRepository(new ArrayList<>());
        System.out.println("All users removed");
    }

    @Override
    public void getUserByName(String userName) {
        userRepository.getUserList()
                .stream()
                .filter(u -> u.getName().equals(userName))
                .forEach(System.out::println);
    }

    @Override
    public void getUserByUserId(String userId) {
        userRepository.getUserList()
                .stream()
                .filter(u -> u.getUserId().equals(userId))
                .forEach(System.out::println);
    }
}
