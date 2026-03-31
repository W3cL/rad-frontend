package com.simats.radisafe.api;

public class OptimizationResponse {
    private String message;
    private OptimizationData optimization;

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public OptimizationData getOptimization() { return optimization; }
    public void setOptimization(OptimizationData optimization) { this.optimization = optimization; }

    public static class OptimizationData {
        private int id;
        private double optimized_dose;

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public double getOptimizedDose() { return optimized_dose; }
        public void setOptimizedDose(double optimized_dose) { this.optimized_dose = optimized_dose; }
    }
}
