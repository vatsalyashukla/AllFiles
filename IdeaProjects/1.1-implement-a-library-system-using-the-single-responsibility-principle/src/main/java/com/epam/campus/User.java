package com.epam.campus;

import java.util.List;

/**
 * Represents a library user.
 */
public class User {

    private String name;
    private String userId;
    private List<Book> issuedBooks;

    public User(String name, String userId, List<Book> issuedBooks) {
        setName(name);
        setUserId(userId);
        this.issuedBooks = issuedBooks;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("User name cannot be empty");
        }
        this.name = name;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }
        this.userId = userId;
    }

    public List<Book> getIssuedBooks() {
        return issuedBooks;
    }

    @Override
    public String toString() {
        return "User{name='" + name + "', userId='" + userId + "', issuedBooks=" + issuedBooks + "}";
    }
}
