package com.foodshare.dto;

public class TaskStatusUpdateDto {
    private String deliveryNotes;
    private String proofImageUrl;

    public TaskStatusUpdateDto() {}

    public String getDeliveryNotes() { return deliveryNotes; }
    public void setDeliveryNotes(String deliveryNotes) { this.deliveryNotes = deliveryNotes; }

    public String getProofImageUrl() { return proofImageUrl; }
    public void setProofImageUrl(String proofImageUrl) { this.proofImageUrl = proofImageUrl; }
}
