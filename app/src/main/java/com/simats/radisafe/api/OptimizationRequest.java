package com.simats.radisafe.api;

public class OptimizationRequest {
    private int patient;
    private int kvp;
    private int mas;
    private String modality;
    private String rotation_time;
    private String slice_thickness;
    private String pitch;
    private String scan_length;
    private double optimized_dose;
    private String message;

    public OptimizationRequest(int patient, int kvp, int mas, String modality, String rotationTime, String sliceThickness, String pitch, String scanLength, double optimizedDose, String message) {
        this.patient = patient;
        this.kvp = kvp;
        this.mas = mas;
        this.modality = modality;
        this.rotation_time = rotationTime;
        this.slice_thickness = sliceThickness;
        this.pitch = pitch;
        this.scan_length = scanLength;
        this.optimized_dose = optimizedDose;
        this.message = message;
    }

    // Getters and Setters
    public int getPatient() { return patient; }
    public void setPatient(int patient) { this.patient = patient; }
    public int getKvp() { return kvp; }
    public void setKvp(int kvp) { this.kvp = kvp; }
    public int getMas() { return mas; }
    public void setMas(int mas) { this.mas = mas; }
    public String getModality() { return modality; }
    public void setModality(String modality) { this.modality = modality; }
    public String getRotationTime() { return rotation_time; }
    public void setRotationTime(String rotationTime) { this.rotation_time = rotationTime; }
    public String getSliceThickness() { return slice_thickness; }
    public void setSliceThickness(String sliceThickness) { this.slice_thickness = sliceThickness; }
    public String getPitch() { return pitch; }
    public void setPitch(String pitch) { this.pitch = pitch; }
    public String getScanLength() { return scan_length; }
    public void setScanLength(String scanLength) { this.scan_length = scanLength; }
    public double getOptimizedDose() { return optimized_dose; }
    public void setOptimizedDose(double optimizedDose) { this.optimized_dose = optimized_dose; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
