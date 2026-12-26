package com.foodshare.service;

import com.foodshare.dto.ImpactReportDto;
import com.foodshare.entity.DonationStatus;
import com.foodshare.entity.User;
import com.foodshare.repository.DonationRepository;
import org.springframework.stereotype.Service;

@Service
public class ImpactService {

    private final DonationRepository donationRepository;

    public ImpactService(DonationRepository donationRepository) {
        this.donationRepository = donationRepository;
    }

    public ImpactReportDto getGlobalImpact() {
        Double totalKg = donationRepository.sumDeliveredQuantityKg();
        Long totalMeals = donationRepository.sumDeliveredServings();
        long totalDonations = donationRepository.count();
        long completed = donationRepository.countByStatus(DonationStatus.DELIVERED);

        return new ImpactReportDto(totalKg, totalMeals, totalDonations, completed);
    }

    public ImpactReportDto getDonorImpact(User donor) {
        Double totalKg = donationRepository.sumDeliveredQuantityKgByDonor(donor);
        Long totalMeals = donationRepository.sumDeliveredServingsByDonor(donor);
        long totalDonations = donationRepository.findByDonorOrderByCreatedAtDesc(donor).size();
        long completed = donationRepository.findByDonorOrderByCreatedAtDesc(donor).stream()
                .filter(d -> d.getStatus() == DonationStatus.DELIVERED)
                .count();

        return new ImpactReportDto(totalKg, totalMeals, totalDonations, completed);
    }
}
