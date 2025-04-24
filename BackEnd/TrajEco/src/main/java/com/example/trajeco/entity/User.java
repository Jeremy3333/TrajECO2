package com.example.trajeco.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.List;

@Entity
public class User {
    @Id
    private String login; // User ID (not generated)

    private String password;

    @Enumerated(EnumType.STRING)
    private UserType type; // User type: ADMIN or NORMAL

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Journey> journeys;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AddedData> addedData;

    private boolean isLoggedIn; // New field to track login status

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

    public List<Journey> getJourneys() {
        return journeys;
    }

    public void setJourneys(List<Journey> journeys) {
        this.journeys = journeys;
    }

    public List<AddedData> getAddedData() {
        return addedData;
    }

    public void setAddedData(List<AddedData> addedData) {
        this.addedData = addedData;
    }

    public boolean isLoggedIn() {
        return isLoggedIn;
    }

    public void setLoggedIn(boolean loggedIn) {
        isLoggedIn = loggedIn;
    }

    // Logout logic
    public void logout() {
        this.isLoggedIn = false;
    }

    public enum UserType {
        ADMIN, NORMAL
    }
}