package com.foodshare.dto;

import com.foodshare.entity.StorageCondition;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public class DonationRequestDto {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Food category is required")
    private String foodCategory;

    @NotNull(message = "Quantity in kg is required")
    @Positive(message = "Quantity must be positive")
    private Double quantityKg;

    @Positive(message = "Estimated servings must be positive")
    private Integer estimatedServings;

    @NotNull(message = "Vegetarian flag is required")
    private Boolean isVegetarian;

    private String packagingType;

    private StorageCondition storageCondition = StorageCondition.AMBIENT;

    @NotNull(message = "Cooked/prepared time is required")
    private Instant cookedTime;

    @NotNull(message = "Expiry time is required")
    @Future(message = "Expiry time must be in the future")
    private Instant expiryTime;

    @NotBlank(message = "Pickup address is required")
    private String pickupAddress;

    @NotNull(message = "Pickup latitude is required")
    private Double pickupLatitude;

    @NotNull(message = "Pickup longitude is required")
    private Double pickupLongitude;

    private String imageUrl;

    @NotBlank(message = "Contact phone is required")
    private String contactPhone;

    public DonationRequestDto() {}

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

    public StorageCondition getStorageCondition() { return storageCondition; }
    public void setStorageCondition(StorageCondition storageCondition) { this.storageCondition = storageCondition; }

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

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
}
