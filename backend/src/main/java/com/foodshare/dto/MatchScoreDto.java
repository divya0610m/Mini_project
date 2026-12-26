package com.foodshare.dto;

import com.foodshare.entity.User;

public class MatchScoreDto {
    private Long receiverId;
    private String receiverName;
    private String organizationName;
    private String address;
    private Double latitude;
    private Double longitude;
    private Double capacityKg;
    private boolean verified;
    private double totalScore;
    private MatchingBreakdownDto breakdown;

    // Algorithm 1 & Spoilage-Risk fields
    private boolean eligible = true;
    private String feasibilityReason = "Passed Algorithm 1 compatibility filters";
    private Double spoilageRiskScore;
    private String spoilageRiskLevel;

    public MatchScoreDto() {}

    public MatchScoreDto(User receiver, double totalScore, MatchingBreakdownDto breakdown) {
        this.receiverId = receiver.getId();
        this.receiverName = receiver.getFullName();
        this.organizationName = receiver.getOrganizationName();
        this.address = receiver.getAddress();
        this.latitude = receiver.getLatitude();
        this.longitude = receiver.getLongitude();
        this.capacityKg = receiver.getCapacityKg();
        this.verified = receiver.isVerified();
        this.totalScore = totalScore;
        this.breakdown = breakdown;
    }

    public MatchScoreDto(User receiver, double totalScore, MatchingBreakdownDto breakdown,
                         boolean eligible, String feasibilityReason, Double spoilageRiskScore, String spoilageRiskLevel) {
        this(receiver, totalScore, breakdown);
        this.eligible = eligible;
        this.feasibilityReason = feasibilityReason;
        this.spoilageRiskScore = spoilageRiskScore;
        this.spoilageRiskLevel = spoilageRiskLevel;
    }

    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Double getCapacityKg() { return capacityKg; }
    public void setCapacityKg(Double capacityKg) { this.capacityKg = capacityKg; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public double getTotalScore() { return totalScore; }
    public void setTotalScore(double totalScore) { this.totalScore = totalScore; }

    public MatchingBreakdownDto getBreakdown() { return breakdown; }
    public void setBreakdown(MatchingBreakdownDto breakdown) { this.breakdown = breakdown; }

    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }

    public String getFeasibilityReason() { return feasibilityReason; }
    public void setFeasibilityReason(String feasibilityReason) { this.feasibilityReason = feasibilityReason; }

    public Double getSpoilageRiskScore() { return spoilageRiskScore; }
    public void setSpoilageRiskScore(Double spoilageRiskScore) { this.spoilageRiskScore = spoilageRiskScore; }

    public String getSpoilageRiskLevel() { return spoilageRiskLevel; }
    public void setSpoilageRiskLevel(String spoilageRiskLevel) { this.spoilageRiskLevel = spoilageRiskLevel; }
}
