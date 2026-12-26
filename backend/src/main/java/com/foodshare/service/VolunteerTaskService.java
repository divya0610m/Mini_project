package com.foodshare.service;

import com.foodshare.dto.TaskStatusUpdateDto;
import com.foodshare.dto.VolunteerTaskDto;
import com.foodshare.entity.*;
import com.foodshare.exception.InvalidStateTransitionException;
import com.foodshare.exception.ResourceNotFoundException;
import com.foodshare.exception.UnauthorizedActionException;
import com.foodshare.repository.DonationRepository;
import com.foodshare.repository.FoodRequestRepository;
import com.foodshare.repository.UserRepository;
import com.foodshare.repository.VolunteerTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VolunteerTaskService {

    private final VolunteerTaskRepository volunteerTaskRepository;
    private final DonationRepository donationRepository;
    private final FoodRequestRepository foodRequestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public VolunteerTaskService(VolunteerTaskRepository volunteerTaskRepository,
                                DonationRepository donationRepository,
                                FoodRequestRepository foodRequestRepository,
                                UserRepository userRepository,
                                NotificationService notificationService) {
        this.volunteerTaskRepository = volunteerTaskRepository;
        this.donationRepository = donationRepository;
        this.foodRequestRepository = foodRequestRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public List<VolunteerTaskDto> getAvailableTasks() {
        // Donations that are ACCEPTED and either don't have a task yet or have an unassigned task
        List<Donation> acceptedDonations = donationRepository.findByStatusOrderByExpiryTimeAsc(DonationStatus.ACCEPTED);

        List<VolunteerTaskDto> list = new ArrayList<>();
        for (Donation d : acceptedDonations) {
            Optional<VolunteerTask> existingTask = volunteerTaskRepository.findByDonation(d);
            if (existingTask.isEmpty()) {
                VolunteerTaskDto dto = new VolunteerTaskDto();
                dto.setDonationId(d.getId());
                dto.setDonationTitle(d.getTitle());
                dto.setQuantityKg(d.getQuantityKg());
                dto.setPickupAddress(d.getPickupAddress());
                dto.setPickupLatitude(d.getPickupLatitude());
                dto.setPickupLongitude(d.getPickupLongitude());
                dto.setContactPhone(d.getContactPhone());
                dto.setDonation(new com.foodshare.dto.DonationResponseDto(d));
                list.add(dto);
            }
        }
        return list;
    }

    public List<VolunteerTaskDto> getMyTasks(User volunteer) {
        return volunteerTaskRepository.findByVolunteerOrderByAssignedAtDesc(volunteer).stream()
                .map(VolunteerTaskDto::new)
                .collect(Collectors.toList());
    }

    @Transactional
    public VolunteerTaskDto claimTask(Long donationId, User volunteer) {
        if (volunteer.getRole() != Role.ROLE_VOLUNTEER && volunteer.getRole() != Role.ROLE_ADMIN) {
            throw new UnauthorizedActionException("Only volunteers can claim pickup tasks");
        }

        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found"));

        if (donation.getStatus() != DonationStatus.ACCEPTED) {
            throw new InvalidStateTransitionException("Donation is not in ACCEPTED state. Current state: " + donation.getStatus());
        }

        Optional<VolunteerTask> existing = volunteerTaskRepository.findByDonation(donation);
        if (existing.isPresent()) {
            throw new InvalidStateTransitionException("This task has already been claimed by another volunteer");
        }

        VolunteerTask task = new VolunteerTask();
        task.setDonation(donation);
        task.setVolunteer(volunteer);
        task.setTaskStatus(TaskStatus.ASSIGNED);
        task.setAssignedAt(Instant.now());

        VolunteerTask saved = volunteerTaskRepository.save(task);

        notificationService.createNotification(
                donation.getDonor(),
                "Volunteer Assigned",
                volunteer.getFullName() + " has accepted the task to pick up '" + donation.getTitle() + "'.",
                "VOLUNTEER_ASSIGNED",
                donation.getId()
        );

        return new VolunteerTaskDto(saved);
    }

    @Transactional
    public VolunteerTaskDto assignVolunteer(Long donationId, Long volunteerId, User caller) {
        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found"));

        if (!donation.getDonor().getId().equals(caller.getId()) && caller.getRole() != Role.ROLE_ADMIN) {
            throw new UnauthorizedActionException("Only the donor or an admin can assign volunteers");
        }

        if (donation.getStatus() != DonationStatus.ACCEPTED) {
            throw new InvalidStateTransitionException("Donation is not in ACCEPTED state. Current state: " + donation.getStatus());
        }

        User volunteer = userRepository.findById(volunteerId)
                .orElseThrow(() -> new ResourceNotFoundException("Volunteer not found with id: " + volunteerId));

        if (volunteer.getRole() != Role.ROLE_VOLUNTEER && volunteer.getRole() != Role.ROLE_ADMIN) {
            throw new IllegalArgumentException("Target user is not registered as a volunteer");
        }

        VolunteerTask task = volunteerTaskRepository.findByDonation(donation)
                .orElseGet(() -> {
                    VolunteerTask t = new VolunteerTask();
                    t.setDonation(donation);
                    return t;
                });

        task.setVolunteer(volunteer);
        task.setTaskStatus(TaskStatus.ASSIGNED);
        task.setAssignedAt(Instant.now());

        VolunteerTask saved = volunteerTaskRepository.save(task);

        notificationService.createNotification(
                volunteer,
                "New Delivery Task Assigned!",
                "You have been assigned to pick up surplus food: '" + donation.getTitle() + "' from " + donation.getPickupAddress(),
                "TASK_ASSIGNED",
                donation.getId()
        );

        notificationService.createNotification(
                donation.getDonor(),
                "Volunteer Assigned",
                volunteer.getFullName() + " has been assigned to pick up your donation.",
                "VOLUNTEER_ASSIGNED",
                donation.getId()
        );

        return new VolunteerTaskDto(saved);
    }

    @Transactional
    public VolunteerTaskDto markPickedUp(Long taskId, TaskStatusUpdateDto update, User volunteer) {
        VolunteerTask task = volunteerTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (!task.getVolunteer().getId().equals(volunteer.getId()) && volunteer.getRole() != Role.ROLE_ADMIN) {
            throw new UnauthorizedActionException("You can only update your own assigned tasks");
        }

        if (task.getTaskStatus() != TaskStatus.ASSIGNED) {
            throw new InvalidStateTransitionException("Task cannot transition to PICKED_UP from " + task.getTaskStatus());
        }

        task.setTaskStatus(TaskStatus.PICKED_UP);
        task.setPickedUpAt(Instant.now());
        if (update != null) {
            if (update.getDeliveryNotes() != null) task.setDeliveryNotes(update.getDeliveryNotes());
            if (update.getProofImageUrl() != null) task.setProofImageUrl(update.getProofImageUrl());
        }

        Donation donation = task.getDonation();
        donation.setStatus(DonationStatus.PICKED_UP);
        donation.setUpdatedAt(Instant.now());
        donationRepository.save(donation);

        VolunteerTask saved = volunteerTaskRepository.save(task);

        // Notify donor and receiver
        notificationService.createNotification(
                donation.getDonor(),
                "Food Picked Up",
                "Volunteer " + volunteer.getFullName() + " has picked up '" + donation.getTitle() + "' and is on the way to the receiver.",
                "FOOD_PICKED_UP",
                donation.getId()
        );

        return new VolunteerTaskDto(saved);
    }

    @Transactional
    public VolunteerTaskDto markDelivered(Long taskId, TaskStatusUpdateDto update, User volunteer) {
        VolunteerTask task = volunteerTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        if (!task.getVolunteer().getId().equals(volunteer.getId()) && volunteer.getRole() != Role.ROLE_ADMIN) {
            throw new UnauthorizedActionException("You can only update your own assigned tasks");
        }

        if (task.getTaskStatus() != TaskStatus.PICKED_UP) {
            throw new InvalidStateTransitionException("Task must be PICKED_UP before it can be DELIVERED");
        }

        task.setTaskStatus(TaskStatus.DELIVERED);
        task.setDeliveredAt(Instant.now());
        if (update != null) {
            if (update.getDeliveryNotes() != null) task.setDeliveryNotes(update.getDeliveryNotes());
            if (update.getProofImageUrl() != null) task.setProofImageUrl(update.getProofImageUrl());
        }

        Donation donation = task.getDonation();
        donation.setStatus(DonationStatus.DELIVERED);
        donation.setUpdatedAt(Instant.now());
        donationRepository.save(donation);

        VolunteerTask saved = volunteerTaskRepository.save(task);

        // Notify donor & receiver that delivery is complete and feedback is open
        notificationService.createNotification(
                donation.getDonor(),
                "Food Successfully Delivered!",
                "Your donation '" + donation.getTitle() + "' has been safely delivered to the receiver. Please rate your experience!",
                "FOOD_DELIVERED",
                donation.getId()
        );

        return new VolunteerTaskDto(saved);
    }
}
