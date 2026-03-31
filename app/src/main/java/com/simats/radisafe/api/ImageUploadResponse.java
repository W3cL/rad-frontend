package com.simats.radisafe.api;

import com.google.gson.annotations.SerializedName;

public class ImageUploadResponse {
    private boolean success;
    private String message;
    
    @SerializedName("diagnostic_score")
    private double diagnosticScore;
    
    @SerializedName("diagnostic_label")
    private String diagnosticLabel;
    
    private String feedback;
    
    @SerializedName("pacs_status")
    private String pacsStatus;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public double getDiagnosticScore() { return diagnosticScore; }
    public String getDiagnosticLabel() { return diagnosticLabel; }
    public String getFeedback() { return feedback; }
    public String getPacsStatus() { return pacsStatus; }
}
