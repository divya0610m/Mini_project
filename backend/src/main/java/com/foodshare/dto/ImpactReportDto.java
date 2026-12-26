package com.foodshare.dto;

public class ImpactReportDto {
    private Double totalKgSaved;
    private Long totalMealsSaved;
    private Double co2AvoidedKg; // ~ 2.5 kg CO2e per kg food saved
    private Long totalDonationsCount;
    private Long completedDeliveriesCount;

    public ImpactReportDto() {}

    public ImpactReportDto(Double totalKgSaved, Long totalMealsSaved, Long totalDonationsCount, Long completedDeliveriesCount) {
        this.totalKgSaved = Math.round((totalKgSaved != null ? totalKgSaved : 0.0) * 10.0) / 10.0;
        this.totalMealsSaved = totalMealsSaved != null ? totalMealsSaved : 0L;
        this.co2AvoidedKg = Math.round((this.totalKgSaved * 2.5) * 10.0) / 10.0;
        this.totalDonationsCount = totalDonationsCount != null ? totalDonationsCount : 0L;
        this.completedDeliveriesCount = completedDeliveriesCount != null ? completedDeliveriesCount : 0L;
    }

    public Double getTotalKgSaved() { return totalKgSaved; }
    public void setTotalKgSaved(Double totalKgSaved) { this.totalKgSaved = totalKgSaved; }

    public Long getTotalMealsSaved() { return totalMealsSaved; }
    public void setTotalMealsSaved(Long totalMealsSaved) { this.totalMealsSaved = totalMealsSaved; }

    public Double getCo2AvoidedKg() { return co2AvoidedKg; }
    public void setCo2AvoidedKg(Double co2AvoidedKg) { this.co2AvoidedKg = co2AvoidedKg; }

    public Long getTotalDonationsCount() { return totalDonationsCount; }
    public void setTotalDonationsCount(Long totalDonationsCount) { this.totalDonationsCount = totalDonationsCount; }

    public Long getCompletedDeliveriesCount() { return completedDeliveriesCount; }
    public void setCompletedDeliveriesCount(Long completedDeliveriesCount) { this.completedDeliveriesCount = completedDeliveriesCount; }
}
