package com.example.trajeco.model;

import com.example.trajeco.entity.User.UserType;

public class User {
    private String login; // User ID
    private String password;
    private UserType type; // User type: ADMIN or NORMAL
    private boolean isLoggedIn; // Indicates if the user is logged in

    // Constructors
    public User() {
    }

    public User(String login, String password, UserType type, boolean isLoggedIn) {
        this.login = login;
        this.password = password;
        this.type = type;
        this.isLoggedIn = isLoggedIn;
    }

    // Getters and setters
    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserType getType() {
        return type;
    }

    public void setType(UserType type) {
        this.type = type;
    }
}