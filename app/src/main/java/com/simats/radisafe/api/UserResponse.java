package com.simats.radisafe.api;

public class UserResponse {
    private int id;
    private String email;
    private String full_name;
    private String gender;
    private String phone;
    private String license_number;
    private String experience;
    private String specialty;
    private String hospital;
    private String role;
    private boolean email_notifications;
    private String message;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFullName() { return full_name; }
    public void setFullName(String full_name) { this.full_name = full_name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getLicenseNumber() { return license_number; }
    public void setLicenseNumber(String license_number) { this.license_number = license_number; }
    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String getHospital() { return hospital; }
    public void setHospital(String hospital) { this.hospital = hospital; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isEmailNotifications() { return email_notifications; }
    public void setEmailNotifications(boolean email_notifications) { this.email_notifications = email_notifications; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
