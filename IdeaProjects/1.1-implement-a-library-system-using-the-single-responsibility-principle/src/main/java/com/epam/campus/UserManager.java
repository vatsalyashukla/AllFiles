package com.epam.campus;

/**
 * Defines operations related to user management.
 */
public interface UserManager {

     void addUser(User user);

     void removeUser(User user);

     void getAllUsers();

     void removeAllUsers();

     void getUserByName(String userName);

     void getUserByUserId(String userId);
}
