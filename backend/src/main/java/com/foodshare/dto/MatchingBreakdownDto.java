package com.foodshare.dto;

public class MatchingBreakdownDto {
    private double distanceKm;
    private double distanceScore; // 0 - 100
    private double hoursRemaining;
    private double urgencyScore; // 0 - 100
    private double capacityScore; // 0 - 100
    private double historyScore; // 0 - 100
    private double totalScore; // 0 - 100

    public MatchingBreakdownDto() {}

    public MatchingBreakdownDto(double distanceKm, double distanceScore, double hoursRemaining,
                                double urgencyScore, double capacityScore, double historyScore,
                                double totalScore) {
        this.distanceKm = Math.round(distanceKm * 10.0) / 10.0;
        this.distanceScore = Math.round(distanceScore * 10.0) / 10.0;
        this.hoursRemaining = Math.round(hoursRemaining * 10.0) / 10.0;
        this.urgencyScore = Math.round(urgencyScore * 10.0) / 10.0;
        this.capacityScore = Math.round(capacityScore * 10.0) / 10.0;
        this.historyScore = Math.round(historyScore * 10.0) / 10.0;
        this.totalScore = Math.round(totalScore * 10.0) / 10.0;
    }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    public double getDistanceScore() { return distanceScore; }
    public void setDistanceScore(double distanceScore) { this.distanceScore = distanceScore; }

    public double getHoursRemaining() { return hoursRemaining; }
    public void setHoursRemaining(double hoursRemaining) { this.hoursRemaining = hoursRemaining; }

    public double getUrgencyScore() { return urgencyScore; }
    public void setUrgencyScore(double urgencyScore) { this.urgencyScore = urgencyScore; }

    public double getCapacityScore() { return capacityScore; }
    public void setCapacityScore(double capacityScore) { this.capacityScore = capacityScore; }

    public double getHistoryScore() { return historyScore; }
    public void setHistoryScore(double historyScore) { this.historyScore = historyScore; }

    public double getTotalScore() { return totalScore; }
    public void setTotalScore(double totalScore) { this.totalScore = totalScore; }
}
