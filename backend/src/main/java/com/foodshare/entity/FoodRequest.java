package com.foodshare.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "food_requests")
public class FoodRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "donation_id", nullable = false)
    private Donation donation;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.PENDING;

    private Integer requestedServings;

    @Column(length = 1000)
    private String receiverNotes;

    private Double matchScore; // Calculated match score when requested

    @Column(nullable = false, updatable = false)
    private Instant requestedAt = Instant.now();

    private Instant respondedAt;

    @Column(nullable = false)
    private boolean hiddenForReceiver = false;

    private Instant seenAt;

    public FoodRequest() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Donation getDonation() { return donation; }
    public void setDonation(Donation donation) { this.donation = donation; }

    public User getReceiver() { return receiver; }
    public void setReceiver(User receiver) { this.receiver = receiver; }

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

    public boolean isHiddenForReceiver() { return hiddenForReceiver; }
    public void setHiddenForReceiver(boolean hiddenForReceiver) { this.hiddenForReceiver = hiddenForReceiver; }

    public Instant getSeenAt() { return seenAt; }
    public void setSeenAt(Instant seenAt) { this.seenAt = seenAt; }
}
