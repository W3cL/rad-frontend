package com.simats.radisafe.api;

public class PatientDetailsResponse {
    private String message;
    private PatientData patient;

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public PatientData getPatient() { return patient; }
    public void setPatient(PatientData patient) { this.patient = patient; }

    public static class PatientData {
        private int id;
        private String name;
        private String patient_id;

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPatientId() { return patient_id; }
        public void setPatientId(String patient_id) { this.patient_id = patient_id; }
    }
}
