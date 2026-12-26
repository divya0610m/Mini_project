package com.foodshare.dto;

import com.foodshare.entity.FoodRequest;
import com.foodshare.entity.RequestStatus;

import java.time.Instant;

public class FoodRequestResponseDto {
    private Long id;
    private Long donationId;
    private String donationTitle;
    private Long receiverId;
    private String receiverName;
    private String receiverOrg;
    private RequestStatus status;
    private Integer requestedServings;
    private String receiverNotes;
    private Double matchScore;
    private Instant requestedAt;
    private Instant respondedAt;
    private boolean hiddenForReceiver;
    private Instant seenAt;
    private DonationResponseDto donation;

    public FoodRequestResponseDto() {}

    public FoodRequestResponseDto(FoodRequest r) {
        this.id = r.getId();
        if (r.getDonation() != null) {
            this.donationId = r.getDonation().getId();
            this.donationTitle = r.getDonation().getTitle();
            this.donation = new DonationResponseDto(r.getDonation());
        }
        if (r.getReceiver() != null) {
            this.receiverId = r.getReceiver().getId();
            this.receiverName = r.getReceiver().getFullName();
            this.receiverOrg = r.getReceiver().getOrganizationName();
        }
        this.status = r.getStatus();
        this.requestedServings = r.getRequestedServings();
        this.receiverNotes = r.getReceiverNotes();
        this.matchScore = r.getMatchScore();
        this.requestedAt = r.getRequestedAt();
        this.respondedAt = r.getRespondedAt();
        this.hiddenForReceiver = r.isHiddenForReceiver();
        this.seenAt = r.getSeenAt();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDonationId() { return donationId; }
    public void setDonationId(Long donationId) { this.donationId = donationId; }

    public String getDonationTitle() { return donationTitle; }
    public void setDonationTitle(String donationTitle) { this.donationTitle = donationTitle; }

    public Long getReceiverId() { return receiverId; }
    public void setReceiverId(Long receiverId) { this.receiverId = receiverId; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getReceiverOrg() { return receiverOrg; }
    public void setReceiverOrg(String receiverOrg) { this.receiverOrg = receiverOrg; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public Integer getRequestedServings() { return requestedServings; }
    public void setRequestedServings(Integer requestedServings) { this.requestedServings = requestedServings; }

    public String getReceiverNotes() { return receiverNotes; }
    public void setReceiverNotes(String receiverNotes) { this.receiverNotes = receiverNotes; }

    public Double getMatchScore() { return matchScore; }
    public void setMatchScore(Double matchScore) { this.matchScore = matchScore; }

    public Instant getRequestedAt() { return requestedAt; }
    public void setRequestedAt(Instant requestedAt) { this.requestedAt = requestedAt; }

    public Instant getRespondedAt() { return respondedAt; }
    public void setRespondedAt(Instant respondedAt) { this.respondedAt = respondedAt; }

    public DonationResponseDto getDonation() { return donation; }
    public void setDonation(DonationResponseDto donation) { this.donation = donation; }

    public boolean isHiddenForReceiver() { return hiddenForReceiver; }
    public void setHiddenForReceiver(boolean hiddenForReceiver) { this.hiddenForReceiver = hiddenForReceiver; }

    public Instant getSeenAt() { return seenAt; }
    public void setSeenAt(Instant seenAt) { this.seenAt = seenAt; }
}
