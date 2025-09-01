package com.coursemanagement.services;

import com.coursemanagement.models.User;
import com.coursemanagement.utils.DataManager;
import java.util.List;

public class AuthenticationService {
    private static AuthenticationService instance;
    private User currentUser;

    private AuthenticationService() {}

    public static AuthenticationService getInstance() {
        if (instance == null) {
            instance = new AuthenticationService();
        }
        return instance;
    }

    public User authenticate(String username, String password) {
        List<User> users = DataManager.loadUsers();

        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                this.currentUser = user;
                return user;
            }
        }
        return null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        this.currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean hasRole(User.Role role) {
        return currentUser != null && currentUser.getRole() == role;
    }

    public boolean isStudent() {
        return hasRole(User.Role.STUDENT);
    }

    public boolean isAdmin() {
        return hasRole(User.Role.ADMIN);
    }
}
