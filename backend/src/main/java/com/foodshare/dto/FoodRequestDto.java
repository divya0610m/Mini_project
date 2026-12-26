package com.foodshare.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class FoodRequestDto {
    @NotNull(message = "Donation ID is required")
    private Long donationId;

    @Positive(message = "Requested servings must be positive")
    private Integer requestedServings;

    private String receiverNotes;

    public FoodRequestDto() {}

    public Long getDonationId() { return donationId; }
    public void setDonationId(Long donationId) { this.donationId = donationId; }

    public Integer getRequestedServings() { return requestedServings; }
    public void setRequestedServings(Integer requestedServings) { this.requestedServings = requestedServings; }

    public String getReceiverNotes() { return receiverNotes; }
    public void setReceiverNotes(String receiverNotes) { this.receiverNotes = receiverNotes; }
}
