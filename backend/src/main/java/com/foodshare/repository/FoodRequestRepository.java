package com.foodshare.repository;

import com.foodshare.entity.Donation;
import com.foodshare.entity.FoodRequest;
import com.foodshare.entity.RequestStatus;
import com.foodshare.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodRequestRepository extends JpaRepository<FoodRequest, Long> {
    List<FoodRequest> findByDonation(Donation donation);
    List<FoodRequest> findByReceiverOrderByRequestedAtDesc(User receiver);
    List<FoodRequest> findByReceiverAndHiddenForReceiverFalseOrderByRequestedAtDesc(User receiver);
    List<FoodRequest> findByDonationAndStatus(Donation donation, RequestStatus status);
    Optional<FoodRequest> findByDonationAndReceiver(Donation donation, User receiver);
    long countByReceiverAndStatus(User receiver, RequestStatus status);
    long countByReceiver(User receiver);
}
