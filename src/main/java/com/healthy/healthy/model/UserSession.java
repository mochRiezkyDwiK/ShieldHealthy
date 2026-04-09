package com.healthy.healthy.model;

public class UserSession {
    
    // Private constructor untuk utility class
    private UserSession() {
        // Utility class - tidak perlu instance
    }
    private static User loggedInUser;

    public static void setUser(User user) {
        loggedInUser = user;
    }

    public static User getUser() {
        return loggedInUser;
    }

    public static void cleanUser() {
        loggedInUser = null;
    }
}