package com.simats.radisafe.api;

public class RegisterRequest {
    private String email;
    private String password;
    private String full_name;
    private String hospital;
    private String role;

    public RegisterRequest(String email, String password, String full_name, String hospital, String role) {
        this.email = email;
        this.password = password;
        this.full_name = full_name;
        this.hospital = hospital;
        this.role = role;
    }

    // Getters and Setters
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return full_name; }
    public void setFullName(String full_name) { this.full_name = full_name; }
    public String getHospital() { return hospital; }
    public void setHospital(String hospital) { this.hospital = hospital; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
