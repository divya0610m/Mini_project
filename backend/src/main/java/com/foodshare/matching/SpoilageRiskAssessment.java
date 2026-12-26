package com.foodshare.matching;

public class SpoilageRiskAssessment {
    private final double score; // 0.0 to 1.0
    private final String level; // "LOW", "MODERATE", "HIGH"
    private final String reason;
    private final double timeUrgencyFactor;
    private final double perishabilityFactor;
    private final double storageFactor;

    public SpoilageRiskAssessment(double score, String level, String reason,
                                  double timeUrgencyFactor, double perishabilityFactor, double storageFactor) {
        this.score = Math.round(score * 1000.0) / 1000.0;
        this.level = level;
        this.reason = reason;
        this.timeUrgencyFactor = Math.round(timeUrgencyFactor * 1000.0) / 1000.0;
        this.perishabilityFactor = Math.round(perishabilityFactor * 1000.0) / 1000.0;
        this.storageFactor = Math.round(storageFactor * 1000.0) / 1000.0;
    }

    public double getScore() { return score; }
    public String getLevel() { return level; }
    public String getReason() { return reason; }
    public double getTimeUrgencyFactor() { return timeUrgencyFactor; }
    public double getPerishabilityFactor() { return perishabilityFactor; }
    public double getStorageFactor() { return storageFactor; }
}
