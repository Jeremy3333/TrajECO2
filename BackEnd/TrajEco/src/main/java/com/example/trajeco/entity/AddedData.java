package com.example.trajeco.entity;

import java.util.Objects;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "added_data")
public class AddedData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; 

    @ManyToOne
    @JoinColumn(name = "user_login", nullable = false)
    private User user; 

    @Lob
    private String jsonData; 

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getJsonData() {
        return jsonData;
    }

    public void setJsonData(String jsonData) {
        this.jsonData = jsonData;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AddedData addedData = (AddedData) o;
        return Objects.equals(id, addedData.id) &&
               Objects.equals(user, addedData.user) &&
               Objects.equals(jsonData, addedData.jsonData);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, user, jsonData);
    }

    @Override
    public String toString() {
        return "AddedData{" +
                "id=" + id +
                ", user=" + user +
                ", jsonData='" + jsonData + '\'' +
                '}';
    }
}