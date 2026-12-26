package com.foodshare.dto;

import com.foodshare.entity.Donation;
import com.foodshare.entity.DonationStatus;
import com.foodshare.entity.StorageCondition;
import com.foodshare.matching.SpoilageRiskAssessment;

import java.time.Instant;

public class DonationResponseDto {
    private Long id;
    private Long donorId;
    private String donorName;
    private String donorOrg;
    private String title;
    private String description;
    private String foodCategory;
    private Double quantityKg;
    private Integer estimatedServings;
    private Boolean isVegetarian;
    private String packagingType;
    private String storageCondition;
    private Instant cookedTime;
    private Instant expiryTime;
    private String pickupAddress;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private DonationStatus status;
    private String imageUrl;
    private String contactPhone;
    private Instant createdAt;
    private Instant updatedAt;
    private Long minutesRemaining;

    // Research paper metrics
    private Double spoilageRiskScore;
    private String spoilageRiskLevel;
    private String spoilageRiskReason;
    private Double dynamicPriorityScore;
    private String priorityBand;

    public DonationResponseDto() {}

    public DonationResponseDto(Donation d) {
        this.id = d.getId();
        if (d.getDonor() != null) {
            this.donorId = d.getDonor().getId();
            this.donorName = d.getDonor().getFullName();
            this.donorOrg = d.getDonor().getOrganizationName();
        }
        this.title = d.getTitle();
        this.description = d.getDescription();
        this.foodCategory = d.getFoodCategory();
        this.quantityKg = d.getQuantityKg();
        this.estimatedServings = d.getEstimatedServings();
        this.isVegetarian = d.getIsVegetarian();
        this.packagingType = d.getPackagingType();
        this.storageCondition = d.getStorageCondition() != null ? d.getStorageCondition().name() : StorageCondition.AMBIENT.name();
        this.cookedTime = d.getCookedTime();
        this.expiryTime = d.getExpiryTime();
        this.pickupAddress = d.getPickupAddress();
        this.pickupLatitude = d.getPickupLatitude();
        this.pickupLongitude = d.getPickupLongitude();
        this.status = d.getStatus();
        this.imageUrl = d.getImageUrl();
        this.contactPhone = d.getContactPhone();
        this.createdAt = d.getCreatedAt();
        this.updatedAt = d.getUpdatedAt();

        Instant now = Instant.now();
        if (d.getExpiryTime() != null) {
            long diffSeconds = d.getExpiryTime().getEpochSecond() - now.getEpochSecond();
            this.minutesRemaining = Math.max(0, diffSeconds / 60);
        }

        // Compute Spoilage Risk Index S_i(t) (Equation 1)
        double perishability = 0.50;
        if (d.getFoodCategory() != null) {
            String cat = d.getFoodCategory().toLowerCase();
            if (cat.contains("cooked") || cat.contains("meal")) perishability = 0.90;
            else if (cat.contains("dairy") || cat.contains("milk")) perishability = 0.85;
            else if (cat.contains("produce") || cat.contains("fruit") || cat.contains("veg")) perishability = 0.70;
            else if (cat.contains("bakery") || cat.contains("bread")) perishability = 0.50;
            else if (cat.contains("packaged") || cat.contains("canned")) perishability = 0.20;
        }

        double storageFactor = 0.85;
        if (d.getStorageCondition() != null) {
            switch (d.getStorageCondition()) {
                case HOT_HELD: storageFactor = 0.40; break;
                case REFRIGERATED: storageFactor = 0.35; break;
                case FROZEN: storageFactor = 0.10; break;
                default: storageFactor = 0.85; break;
            }
        }

        double urgency = 1.0;
        if (d.getExpiryTime() != null) {
            long remaining = Math.max(0, d.getExpiryTime().getEpochSecond() - now.getEpochSecond());
            Instant cooked = d.getCookedTime() != null ? d.getCookedTime() :
                    (d.getCreatedAt() != null ? d.getCreatedAt() : now.minusSeconds(7200));
            long total = Math.max(60, d.getExpiryTime().getEpochSecond() - cooked.getEpochSecond());
            urgency = Math.max(0.0, Math.min(1.0, 1.0 - ((double) remaining / total)));
        }

        double sScore = (0.50 * urgency) + (0.30 * perishability) + (0.20 * storageFactor);
        sScore = Math.max(0.0, Math.min(1.0, sScore));
        this.spoilageRiskScore = Math.round(sScore * 1000.0) / 1000.0;

        if (sScore >= 0.70) {
            this.spoilageRiskLevel = "HIGH";
            this.spoilageRiskReason = "Critical spoilage risk: high perishability and advancing shelf-life consumption";
        } else if (sScore >= 0.40) {
            this.spoilageRiskLevel = "MODERATE";
            this.spoilageRiskReason = "Moderate spoilage risk: consumption recommended within safe shelf-life window";
        } else {
            this.spoilageRiskLevel = "LOW";
            this.spoilageRiskReason = "Low spoilage risk: preserved storage or shelf-stable food category";
        }

        // Compute Dynamic Priority Score P_i(t) (Equation 2)
        double demand = 0.70;
        if (d.getFoodCategory() != null && d.getFoodCategory().equalsIgnoreCase("Cooked Meals")) {
            demand = 0.80;
        }
        double pScore = 100.0 * ((0.30 * urgency) + (0.25 * sScore) + (0.15 * demand) + (0.15 * 0.75) + (0.15 * 0.70));
        this.dynamicPriorityScore = Math.round(pScore * 10.0) / 10.0;

        if (pScore >= 75.0) {
            this.priorityBand = "CRITICAL";
        } else if (pScore >= 55.0) {
            this.priorityBand = "HIGH";
        } else if (pScore >= 35.0) {
            this.priorityBand = "MEDIUM";
        } else {
            this.priorityBand = "LOW";
        }
    }

    public DonationResponseDto(Donation d, SpoilageRiskAssessment assessment, PriorityBreakdownDto priority) {
        this(d);
        if (assessment != null) {
            this.spoilageRiskScore = assessment.getScore();
            this.spoilageRiskLevel = assessment.getLevel();
            this.spoilageRiskReason = assessment.getReason();
        }
        if (priority != null) {
            this.dynamicPriorityScore = priority.getTotalScore();
            this.priorityBand = priority.getPriorityBand();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDonorId() { return donorId; }
    public void setDonorId(Long donorId) { this.donorId = donorId; }

    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }

    public String getDonorOrg() { return donorOrg; }
    public void setDonorOrg(String donorOrg) { this.donorOrg = donorOrg; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getFoodCategory() { return foodCategory; }
    public void setFoodCategory(String foodCategory) { this.foodCategory = foodCategory; }

    public Double getQuantityKg() { return quantityKg; }
    public void setQuantityKg(Double quantityKg) { this.quantityKg = quantityKg; }

    public Integer getEstimatedServings() { return estimatedServings; }
    public void setEstimatedServings(Integer estimatedServings) { this.estimatedServings = estimatedServings; }

    public Boolean getIsVegetarian() { return isVegetarian; }
    public void setIsVegetarian(Boolean isVegetarian) { this.isVegetarian = isVegetarian; }

    public String getPackagingType() { return packagingType; }
    public void setPackagingType(String packagingType) { this.packagingType = packagingType; }

    public String getStorageCondition() { return storageCondition; }
    public void setStorageCondition(String storageCondition) { this.storageCondition = storageCondition; }

    public Instant getCookedTime() { return cookedTime; }
    public void setCookedTime(Instant cookedTime) { this.cookedTime = cookedTime; }

    public Instant getExpiryTime() { return expiryTime; }
    public void setExpiryTime(Instant expiryTime) { this.expiryTime = expiryTime; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public Double getPickupLatitude() { return pickupLatitude; }
    public void setPickupLatitude(Double pickupLatitude) { this.pickupLatitude = pickupLatitude; }

    public Double getPickupLongitude() { return pickupLongitude; }
    public void setPickupLongitude(Double pickupLongitude) { this.pickupLongitude = pickupLongitude; }

    public DonationStatus getStatus() { return status; }
    public void setStatus(DonationStatus status) { this.status = status; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public Long getMinutesRemaining() { return minutesRemaining; }
    public void setMinutesRemaining(Long minutesRemaining) { this.minutesRemaining = minutesRemaining; }

    public Double getSpoilageRiskScore() { return spoilageRiskScore; }
    public void setSpoilageRiskScore(Double spoilageRiskScore) { this.spoilageRiskScore = spoilageRiskScore; }

    public String getSpoilageRiskLevel() { return spoilageRiskLevel; }
    public void setSpoilageRiskLevel(String spoilageRiskLevel) { this.spoilageRiskLevel = spoilageRiskLevel; }

    public String getSpoilageRiskReason() { return spoilageRiskReason; }
    public void setSpoilageRiskReason(String spoilageRiskReason) { this.spoilageRiskReason = spoilageRiskReason; }

    public Double getDynamicPriorityScore() { return dynamicPriorityScore; }
    public void setDynamicPriorityScore(Double dynamicPriorityScore) { this.dynamicPriorityScore = dynamicPriorityScore; }

    public String getPriorityBand() { return priorityBand; }
    public void setPriorityBand(String priorityBand) { this.priorityBand = priorityBand; }
}
