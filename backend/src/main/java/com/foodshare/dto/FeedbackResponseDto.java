package com.foodshare.dto;

import com.foodshare.entity.Feedback;

import java.time.Instant;

public class FeedbackResponseDto {
    private Long id;
    private Long donationId;
    private Long fromUserId;
    private String fromUserName;
    private Long toUserId;
    private String toUserName;
    private Integer rating;
    private String comments;
    private Instant createdAt;

    public FeedbackResponseDto() {}

    public FeedbackResponseDto(Feedback f) {
        this.id = f.getId();
        if (f.getDonation() != null) this.donationId = f.getDonation().getId();
        if (f.getFromUser() != null) {
            this.fromUserId = f.getFromUser().getId();
            this.fromUserName = f.getFromUser().getFullName();
        }
        if (f.getToUser() != null) {
            this.toUserId = f.getToUser().getId();
            this.toUserName = f.getToUser().getFullName();
        }
        this.rating = f.getRating();
        this.comments = f.getComments();
        this.createdAt = f.getCreatedAt();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDonationId() { return donationId; }
    public void setDonationId(Long donationId) { this.donationId = donationId; }

    public Long getFromUserId() { return fromUserId; }
    public void setFromUserId(Long fromUserId) { this.fromUserId = fromUserId; }

    public String getFromUserName() { return fromUserName; }
    public void setFromUserName(String fromUserName) { this.fromUserName = fromUserName; }

    public Long getToUserId() { return toUserId; }
    public void setToUserId(Long toUserId) { this.toUserId = toUserId; }

    public String getToUserName() { return toUserName; }
    public void setToUserName(String toUserName) { this.toUserName = toUserName; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
