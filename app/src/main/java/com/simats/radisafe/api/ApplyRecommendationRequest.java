package com.simats.radisafe.api;

public class ApplyRecommendationRequest {
    private int patient_id;
    private String modality;

    public ApplyRecommendationRequest(int patientId, String modality) {
        this.patient_id = patientId;
        this.modality = modality;
    }

    public int getPatientId() { return patient_id; }
    public void setPatientId(int patientId) { this.patient_id = patientId; }
    public String getModality() { return modality; }
    public void setModality(String modality) { this.modality = modality; }
}
