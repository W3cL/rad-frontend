package com.simats.radisafe.api;

public class MachineDetailsRequest {
    private int patient; // Patient ID
    private String manufacturer;
    private String model;
    private String modality;
    private String serial_number;
    private String tube_age;
    private String detector;

    public MachineDetailsRequest(int patient, String manufacturer, String model, String modality,
                                 String serial_number, String tube_age, String detector) {
        this.patient = patient;
        this.manufacturer = manufacturer;
        this.model = model;
        this.modality = modality;
        this.serial_number = serial_number;
        this.tube_age = tube_age;
        this.detector = detector;
    }

    // Getters and Setters
    public int getPatient() { return patient; }
    public void setPatient(int patient) { this.patient = patient; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getModality() { return modality; }
    public void setModality(String modality) { this.modality = modality; }
    public String getSerialNumber() { return serial_number; }
    public void setSerialNumber(String serial_number) { this.serial_number = serial_number; }
    public String getTubeAge() { return tube_age; }
    public void setTubeAge(String tube_age) { this.tube_age = tube_age; }
    public String getDetector() { return detector; }
    public void setDetector(String detector) { this.detector = detector; }
}
