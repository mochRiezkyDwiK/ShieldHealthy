package com.shieldhealthy.config;

import com.shieldhealthy.model.User;
import org.springframework.stereotype.Component;

@Component
public class SessionManager {

    private User currentUser;

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public void clearSession() {
        this.currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
