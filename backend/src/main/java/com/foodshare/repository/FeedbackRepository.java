package com.foodshare.repository;

import com.foodshare.entity.Donation;
import com.foodshare.entity.Feedback;
import com.foodshare.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByToUserOrderByCreatedAtDesc(User toUser);
    List<Feedback> findByDonation(Donation donation);

    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.toUser = :user")
    Double getAverageRatingForUser(@Param("user") User user);
}
