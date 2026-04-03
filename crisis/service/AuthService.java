package com.crisis.service;

import com.crisis.dao.UserDao;
import com.crisis.model.User;

import java.util.Optional;

/**
 * Authentication and user management service.
 */
public class AuthService {
    private final UserDao userDao = new UserDao();
    private User currentUser;

    public Optional<User> login(String username, String password) {
        return userDao.findByUsername(username)
                .filter(u -> u.getPasswordHash().equals(password));
    }

    public boolean register(String username, String password, String fullName, String email, String phone) {
        if (userDao.findByUsername(username).isPresent()) return false;
        User user = new User(username, password, fullName);
        user.setEmail(email);
        user.setPhone(phone);
        return userDao.create(user);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }
}
