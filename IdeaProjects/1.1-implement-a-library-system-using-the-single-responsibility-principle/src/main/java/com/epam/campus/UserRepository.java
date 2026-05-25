package com.epam.campus;

import java.util.List;

/**
 * Repository class responsible for storing users.
 */
public class UserRepository {

    private List<User> userList;

    public UserRepository(List<User> userList) {
        this.userList = userList;
    }

    public List<User> getUserList() {
        return userList;
    }

    public void addUser(User user) {
        userList.add(user);
    }

    public void removeUser(User user) {
        userList.remove(user);
    }
}
