package com.foodshare.dto;

public class PriorityBreakdownDto {
    private double totalScore;        // 0.0 to 100.0
    private double urgencyFactor;     // 0.0 to 1.0 (weight 0.30)
    private double spoilageRisk;      // 0.0 to 1.0 (weight 0.25)
    private double demandFactor;      // 0.0 to 1.0 (weight 0.15)
    private double proximityFactor;   // 0.0 to 1.0 (weight 0.15)
    private double availabilityFactor;// 0.0 to 1.0 (weight 0.15)
    private String priorityBand;      // "CRITICAL", "HIGH", "MEDIUM", "LOW"

    public PriorityBreakdownDto() {}

    public PriorityBreakdownDto(double totalScore, double urgencyFactor, double spoilageRisk,
                                double demandFactor, double proximityFactor, double availabilityFactor,
                                String priorityBand) {
        this.totalScore = Math.round(totalScore * 10.0) / 10.0;
        this.urgencyFactor = Math.round(urgencyFactor * 1000.0) / 1000.0;
        this.spoilageRisk = Math.round(spoilageRisk * 1000.0) / 1000.0;
        this.demandFactor = Math.round(demandFactor * 1000.0) / 1000.0;
        this.proximityFactor = Math.round(proximityFactor * 1000.0) / 1000.0;
        this.availabilityFactor = Math.round(availabilityFactor * 1000.0) / 1000.0;
        this.priorityBand = priorityBand;
    }

    public double getTotalScore() { return totalScore; }
    public void setTotalScore(double totalScore) { this.totalScore = totalScore; }

    public double getUrgencyFactor() { return urgencyFactor; }
    public void setUrgencyFactor(double urgencyFactor) { this.urgencyFactor = urgencyFactor; }

    public double getSpoilageRisk() { return spoilageRisk; }
    public void setSpoilageRisk(double spoilageRisk) { this.spoilageRisk = spoilageRisk; }

    public double getDemandFactor() { return demandFactor; }
    public void setDemandFactor(double demandFactor) { this.demandFactor = demandFactor; }

    public double getProximityFactor() { return proximityFactor; }
    public void setProximityFactor(double proximityFactor) { this.proximityFactor = proximityFactor; }

    public double getAvailabilityFactor() { return availabilityFactor; }
    public void setAvailabilityFactor(double availabilityFactor) { this.availabilityFactor = availabilityFactor; }

    public String getPriorityBand() { return priorityBand; }
    public void setPriorityBand(String priorityBand) { this.priorityBand = priorityBand; }
}
