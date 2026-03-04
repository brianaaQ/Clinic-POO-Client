package org.example.entities;

import java.time.LocalDate;

public class Patient extends User {
    private LocalDate dateOfBirth;
    private String phone;
    private String address;
    private String allergies;

    // Constructori
    public Patient() {
        super();
        setUserType(UserType.PATIENT);
    }

    public Patient(String email, String firstName, String lastName,
                   LocalDate dateOfBirth, String phone, String address, String allergies) {
        super(email, firstName, lastName, UserType.PATIENT);
        this.dateOfBirth = dateOfBirth;
        this.phone = phone;
        this.address = address;
        this.allergies = allergies;
    }

    // metode Override specifice pentru pacienti
    @Override
    public String getDisplayName() {
        return getFirstName() + " " + getLastName();
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    // Getters and setters
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    @Override
    public String toString() {
        return "Patient{" +
                "id=" + getId() +
                ", email='" + getEmail() + '\'' +
                ", firstName='" + getFirstName() + '\'' +
                ", lastName='" + getLastName() + '\'' +
                ", phone='" + phone + '\'' +
                ", address='" + address + '\'' +
                ", allergies='" + allergies + '\'' +
                '}';
    }
}
