package com.foodshare.service;

import com.foodshare.dto.FeedbackDto;
import com.foodshare.dto.FeedbackResponseDto;
import com.foodshare.entity.*;
import com.foodshare.exception.InvalidStateTransitionException;
import com.foodshare.exception.ResourceNotFoundException;
import com.foodshare.repository.DonationRepository;
import com.foodshare.repository.FeedbackRepository;
import com.foodshare.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final DonationRepository donationRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public FeedbackService(FeedbackRepository feedbackRepository,
                           DonationRepository donationRepository,
                           UserRepository userRepository,
                           NotificationService notificationService) {
        this.feedbackRepository = feedbackRepository;
        this.donationRepository = donationRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public FeedbackResponseDto submitFeedback(FeedbackDto dto, User fromUser) {
        Donation donation = donationRepository.findById(dto.getDonationId())
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found"));

        if (donation.getStatus() != DonationStatus.DELIVERED) {
            throw new InvalidStateTransitionException("Feedback can only be submitted after the food has been DELIVERED");
        }

        User toUser = userRepository.findById(dto.getToUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Recipient user not found"));

        Feedback feedback = new Feedback();
        feedback.setDonation(donation);
        feedback.setFromUser(fromUser);
        feedback.setToUser(toUser);
        feedback.setRating(dto.getRating());
        feedback.setComments(dto.getComments());
        feedback.setCreatedAt(Instant.now());

        Feedback saved = feedbackRepository.save(feedback);

        notificationService.createNotification(
                toUser,
                "New Rating Received",
                fromUser.getFullName() + " gave you a " + dto.getRating() + "-star rating with comments.",
                "NEW_FEEDBACK",
                donation.getId()
        );

        return new FeedbackResponseDto(saved);
    }

    public List<FeedbackResponseDto> getFeedbackForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return feedbackRepository.findByToUserOrderByCreatedAtDesc(user).stream()
                .map(FeedbackResponseDto::new)
                .collect(Collectors.toList());
    }

    public Double getAverageRating(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Double avg = feedbackRepository.getAverageRatingForUser(user);
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 5.0;
    }
}
