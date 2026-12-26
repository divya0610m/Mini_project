package com.foodshare.service;

import com.foodshare.dto.AdminAnalyticsDto;
import com.foodshare.dto.ImpactReportDto;
import com.foodshare.dto.UserManagementDto;
import com.foodshare.entity.DonationStatus;
import com.foodshare.entity.Role;
import com.foodshare.entity.User;
import com.foodshare.exception.ResourceNotFoundException;
import com.foodshare.repository.DonationRepository;
import com.foodshare.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final DonationRepository donationRepository;
    private final ImpactService impactService;
    private final NotificationService notificationService;

    public AdminService(UserRepository userRepository,
                        DonationRepository donationRepository,
                        ImpactService impactService,
                        NotificationService notificationService) {
        this.userRepository = userRepository;
        this.donationRepository = donationRepository;
        this.impactService = impactService;
        this.notificationService = notificationService;
    }

    public AdminAnalyticsDto getAnalytics() {
        AdminAnalyticsDto dto = new AdminAnalyticsDto();
        dto.setImpact(impactService.getGlobalImpact());
        dto.setTotalUsers(userRepository.count());
        dto.setTotalDonors(userRepository.countByRole(Role.ROLE_DONOR));
        dto.setTotalReceivers(userRepository.countByRole(Role.ROLE_RECEIVER));
        dto.setTotalVolunteers(userRepository.countByRole(Role.ROLE_VOLUNTEER));

        long unverifiedReceivers = userRepository.findByRoleAndVerified(Role.ROLE_RECEIVER, false).size();
        dto.setPendingNgoVerifications(unverifiedReceivers);

        Map<String, Long> statusMap = new HashMap<>();
        for (DonationStatus s : DonationStatus.values()) {
            statusMap.put(s.name(), donationRepository.countByStatus(s));
        }
        dto.setDonationsByStatus(statusMap);

        return dto;
    }

    public List<UserManagementDto> getAllUsers(Role roleFilter) {
        List<User> list = (roleFilter != null) ?
                userRepository.findByRole(roleFilter) :
                userRepository.findAll();

        return list.stream().map(UserManagementDto::new).collect(Collectors.toList());
    }

    @Transactional
    public UserManagementDto verifyUser(Long userId, boolean approve) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setVerified(approve);
        User saved = userRepository.save(user);

        notificationService.createNotification(
                saved,
                approve ? "Organization Verified!" : "Verification Status Update",
                approve ? "Congratulations! Your NGO profile has been verified by the administrator. You can now request food donations."
                        : "Your NGO verification status was updated by the administrator.",
                "VERIFICATION_UPDATE",
                null
        );

        return new UserManagementDto(saved);
    }
}
