package com.foodshare.repository;

import com.foodshare.entity.Donation;
import com.foodshare.entity.DonationStatus;
import com.foodshare.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {
    List<Donation> findByDonorOrderByCreatedAtDesc(User donor);
    List<Donation> findByStatusOrderByExpiryTimeAsc(DonationStatus status);
    List<Donation> findByStatusInOrderByExpiryTimeAsc(List<DonationStatus> statuses);

    @Query("SELECT d FROM Donation d WHERE d.status IN :statuses AND d.expiryTime <= :now")
    List<Donation> findExpiredDonations(@Param("statuses") List<DonationStatus> statuses, @Param("now") Instant now);

    long countByStatus(DonationStatus status);

    @Query("SELECT COALESCE(SUM(d.quantityKg), 0.0) FROM Donation d WHERE d.status = 'DELIVERED'")
    Double sumDeliveredQuantityKg();

    @Query("SELECT COALESCE(SUM(d.quantityKg), 0.0) FROM Donation d WHERE d.donor = :donor AND d.status = 'DELIVERED'")
    Double sumDeliveredQuantityKgByDonor(@Param("donor") User donor);

    @Query("SELECT COALESCE(SUM(d.estimatedServings), 0) FROM Donation d WHERE d.status = 'DELIVERED'")
    Long sumDeliveredServings();

    @Query("SELECT COALESCE(SUM(d.estimatedServings), 0) FROM Donation d WHERE d.donor = :donor AND d.status = 'DELIVERED'")
    Long sumDeliveredServingsByDonor(@Param("donor") User donor);
}
