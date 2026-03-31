package com.simats.radisafe.api;

public class PatientDetailsRequest {
    private String name;
    private String patient_id;
    private int age;
    private double weight;
    private String gender;
    private String body_region;
    private String special_considerations;

    public PatientDetailsRequest(String name, String patient_id, int age, double weight, 
                                 String gender, String body_region, String special_considerations) {
        this.name = name;
        this.patient_id = patient_id;
        this.age = age;
        this.weight = weight;
        this.gender = gender;
        this.body_region = body_region;
        this.special_considerations = special_considerations;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPatientId() { return patient_id; }
    public void setPatientId(String patient_id) { this.patient_id = patient_id; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getBodyRegion() { return body_region; }
    public void setBodyRegion(String body_region) { this.body_region = body_region; }
    public String getSpecialConsiderations() { return special_considerations; }
    public void setSpecialConsiderations(String special_considerations) { this.special_considerations = special_considerations; }
}
