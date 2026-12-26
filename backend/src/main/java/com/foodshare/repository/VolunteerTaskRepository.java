package com.foodshare.repository;

import com.foodshare.entity.Donation;
import com.foodshare.entity.TaskStatus;
import com.foodshare.entity.User;
import com.foodshare.entity.VolunteerTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VolunteerTaskRepository extends JpaRepository<VolunteerTask, Long> {
    Optional<VolunteerTask> findByDonation(Donation donation);
    List<VolunteerTask> findByVolunteerOrderByAssignedAtDesc(User volunteer);
    List<VolunteerTask> findByTaskStatus(TaskStatus status);
    long countByVolunteerAndTaskStatus(User volunteer, TaskStatus status);
}
