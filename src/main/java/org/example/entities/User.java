package org.example.entities;

import java.time.LocalDateTime;

public class User {
    protected Long id;
    protected String email;
    protected String firstName;
    protected String lastName;
    protected UserType userType;
    protected LocalDateTime createdAt;

    public enum UserType {
        DOCTOR, PATIENT
    }

    // Constructori
    public User() {}

    public User(String email, String firstName, String lastName, UserType userType) {
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.userType = userType;
        this.createdAt = LocalDateTime.now();
    }

    //metode pentru comportamente care vor necesite override pt subclase
    public String getDisplayName() {
        return firstName + " " + lastName;
    }

    public String getRole() {
        return userType != null ? userType.toString() : "USER";
    }

    // Getteri si setteri
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public UserType getUserType() { return userType; }
    public void setUserType(UserType userType) { this.userType = userType; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "User{id=" + id + ", email='" + email + "', firstName='" + firstName +
                "', lastName='" + lastName + "', userType=" + userType + "}";
    }
}
