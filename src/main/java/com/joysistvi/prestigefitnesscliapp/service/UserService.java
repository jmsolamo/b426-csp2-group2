package com.joysistvi.prestigefitnesscliapp.service;

import com.joysistvi.prestigefitnesscliapp.model.User;

import java.util.List;

public interface UserService {

    User login(String username, String password);

    boolean registerMember(String firstName, String lastName, String username,
                           String email, String password);

    boolean createInstructor(String firstName, String lastName, String username,
                             String email, String password);

    User findById(int id);

    boolean isUsernameTaken(String username);

    boolean isEmailTaken(String email);

    boolean isValidEmail(String email);

    List<User> getAllActiveUsers();

    List<User> getAllArchivedUsers();

    List<User> getUsersByRole(String role);

    List<User> searchUsers(String keyword);

    boolean updateUser(User user);

    boolean changePassword(int userId, String currentPassword, String newPassword);

    boolean archiveUser(int id);

    boolean restoreUser(int id);

    boolean deleteUser(int id);
}
