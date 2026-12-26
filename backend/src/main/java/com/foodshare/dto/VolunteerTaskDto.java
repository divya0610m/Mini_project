package com.foodshare.dto;

import com.foodshare.entity.TaskStatus;
import com.foodshare.entity.VolunteerTask;

import java.time.Instant;

public class VolunteerTaskDto {
    private Long id;
    private Long donationId;
    private String donationTitle;
    private Double quantityKg;
    private String pickupAddress;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private String contactPhone;
    private Long volunteerId;
    private String volunteerName;
    private TaskStatus taskStatus;
    private Instant assignedAt;
    private Instant pickedUpAt;
    private Instant deliveredAt;
    private String deliveryNotes;
    private String proofImageUrl;
    private DonationResponseDto donation;

    public VolunteerTaskDto() {}

    public VolunteerTaskDto(VolunteerTask t) {
        this.id = t.getId();
        if (t.getDonation() != null) {
            this.donationId = t.getDonation().getId();
            this.donationTitle = t.getDonation().getTitle();
            this.quantityKg = t.getDonation().getQuantityKg();
            this.pickupAddress = t.getDonation().getPickupAddress();
            this.pickupLatitude = t.getDonation().getPickupLatitude();
            this.pickupLongitude = t.getDonation().getPickupLongitude();
            this.contactPhone = t.getDonation().getContactPhone();
            this.donation = new DonationResponseDto(t.getDonation());
        }
        if (t.getVolunteer() != null) {
            this.volunteerId = t.getVolunteer().getId();
            this.volunteerName = t.getVolunteer().getFullName();
        }
        this.taskStatus = t.getTaskStatus();
        this.assignedAt = t.getAssignedAt();
        this.pickedUpAt = t.getPickedUpAt();
        this.deliveredAt = t.getDeliveredAt();
        this.deliveryNotes = t.getDeliveryNotes();
        this.proofImageUrl = t.getProofImageUrl();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDonationId() { return donationId; }
    public void setDonationId(Long donationId) { this.donationId = donationId; }

    public String getDonationTitle() { return donationTitle; }
    public void setDonationTitle(String donationTitle) { this.donationTitle = donationTitle; }

    public Double getQuantityKg() { return quantityKg; }
    public void setQuantityKg(Double quantityKg) { this.quantityKg = quantityKg; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public Double getPickupLatitude() { return pickupLatitude; }
    public void setPickupLatitude(Double pickupLatitude) { this.pickupLatitude = pickupLatitude; }

    public Double getPickupLongitude() { return pickupLongitude; }
    public void setPickupLongitude(Double pickupLongitude) { this.pickupLongitude = pickupLongitude; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public Long getVolunteerId() { return volunteerId; }
    public void setVolunteerId(Long volunteerId) { this.volunteerId = volunteerId; }

    public String getVolunteerName() { return volunteerName; }
    public void setVolunteerName(String volunteerName) { this.volunteerName = volunteerName; }

    public TaskStatus getTaskStatus() { return taskStatus; }
    public void setTaskStatus(TaskStatus taskStatus) { this.taskStatus = taskStatus; }

    public Instant getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Instant assignedAt) { this.assignedAt = assignedAt; }

    public Instant getPickedUpAt() { return pickedUpAt; }
    public void setPickedUpAt(Instant pickedUpAt) { this.pickedUpAt = pickedUpAt; }

    public Instant getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(Instant deliveredAt) { this.deliveredAt = deliveredAt; }

    public String getDeliveryNotes() { return deliveryNotes; }
    public void setDeliveryNotes(String deliveryNotes) { this.deliveryNotes = deliveryNotes; }

    public String getProofImageUrl() { return proofImageUrl; }
    public void setProofImageUrl(String proofImageUrl) { this.proofImageUrl = proofImageUrl; }

    public DonationResponseDto getDonation() { return donation; }
    public void setDonation(DonationResponseDto donation) { this.donation = donation; }
}
