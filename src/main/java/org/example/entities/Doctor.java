package org.example.entities;

public class Doctor extends User {
    private String specialization;
    private boolean requiresReferral;

    // Constructori
    public Doctor() {
        super();
        setUserType(UserType.DOCTOR);
    }

    public Doctor(String email, String firstName, String lastName,
                  String specialization, boolean requiresReferral) {
        super(email, firstName, lastName, UserType.DOCTOR);
        this.specialization = specialization;
        this.requiresReferral = requiresReferral;
    }

    //metode Override pentru comportamentul specific doctorilor
    @Override
    public String getDisplayName() {
        return " " + getFirstName() + " " + getLastName();
    }

    @Override
    public String getRole() {
        return "Doctor - " + specialization;
    }

    //metode importante si pentru alti useri
    public boolean canTreatWithoutReferral() {
        return !requiresReferral;
    }

    public boolean isSpecializedIn(String specialization) {
        return this.specialization.equalsIgnoreCase(specialization);
    }

    // Getteri si setteri
    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public boolean isRequiresReferral() {
        return requiresReferral;
    }

    public void setRequiresReferral(boolean requiresReferral) {
        this.requiresReferral = requiresReferral;
    }

    @Override
    public String toString() {
        return "Doctor{" +
                "id=" + getId() +
                ", email='" + getEmail() + '\'' +
                ", firstName='" + getFirstName() + '\'' +
                ", lastName='" + getLastName() + '\'' +
                ", specialization='" + specialization + '\'' +
                ", requiresReferral=" + requiresReferral +
                '}';
    }

}
