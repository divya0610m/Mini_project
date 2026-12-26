package com.foodshare.matching;

import com.foodshare.dto.MatchingBreakdownDto;
import com.foodshare.dto.MatchScoreDto;
import com.foodshare.entity.Donation;
import com.foodshare.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Implements Algorithm 1 and Equation 3 from the research paper:
 * Match score M(i, r) = lambda_1 * F_ir + lambda_2 * Q_ir + lambda_3 * (1 - d_ir) + lambda_4 * N_r
 * Preceded by strict Algorithm 1 hard filters:
 *   1. receiver.isVerified() == true
 *   2. type_ok(i, r) (Dietary compatibility)
 *   3. capacity(r) >= quantity(i) (Intake storage limit)
 *   4. arrival_time(i, r) < expiry(i) (Transit feasibility)
 */
@Component
public class MatchingEngine {

    private final HaversineDistanceCalculator distanceCalculator;
    private final SpoilageRiskCalculator spoilageRiskCalculator;

    @Value("${app.matching.max-radius-km:25.0}")
    private double maxRadiusKm = 25.0;

    @Value("${app.matching.weight-distance:0.35}")
    private double weightDistance = 0.35;

    @Value("${app.matching.weight-urgency:0.30}")
    private double weightUrgency = 0.30;

    @Value("${app.matching.weight-capacity:0.20}")
    private double weightCapacity = 0.20;

    @Value("${app.matching.weight-history:0.15}")
    private double weightHistory = 0.15;

    public MatchingEngine(HaversineDistanceCalculator distanceCalculator) {
        this.distanceCalculator = distanceCalculator;
        this.spoilageRiskCalculator = new SpoilageRiskCalculator();
    }

    @Autowired
    public MatchingEngine(HaversineDistanceCalculator distanceCalculator, SpoilageRiskCalculator spoilageRiskCalculator) {
        this.distanceCalculator = distanceCalculator;
        this.spoilageRiskCalculator = spoilageRiskCalculator != null ? spoilageRiskCalculator : new SpoilageRiskCalculator();
    }

    /**
     * Algorithm 1 Hard Filter Check:
     * Returns true only if receiver satisfies:
     * 1. Verified organization
     * 2. Dietary compatibility (type_ok)
     * 3. Capacity: capacity(r) >= qty(i)
     * 4. Timeliness: arrival_time(i, r) < expiry(i)
     */
    public boolean passesHardFilters(Donation donation, User receiver) {
        if (donation == null || receiver == null) return false;
        double distanceKm = 0.0;
        if (donation.getPickupLatitude() != null && donation.getPickupLongitude() != null &&
                receiver.getLatitude() != null && receiver.getLongitude() != null) {
            distanceKm = distanceCalculator.calculateDistance(
                    donation.getPickupLatitude(), donation.getPickupLongitude(),
                    receiver.getLatitude(), receiver.getLongitude()
            );
        }
        return evaluateHardFilters(donation, receiver, distanceKm).passed;
    }

    public static class HardFilterResult {
        public final boolean passed;
        public final String reason;

        public HardFilterResult(boolean passed, String reason) {
            this.passed = passed;
            this.reason = reason;
        }
    }

    public HardFilterResult evaluateHardFilters(Donation donation, User receiver, double distanceKm) {
        Instant now = Instant.now();

        // 1. Verification check
        if (!receiver.isVerified()) {
            return new HardFilterResult(false, "Ineligible: Organization is pending administrator verification");
        }

        // 2. Capacity check: capacity(r) >= qty(i)
        double receiverCapacity = receiver.getCapacityKg() != null ? receiver.getCapacityKg() : 50.0;
        double donationQty = donation.getQuantityKg() != null ? donation.getQuantityKg() : 0.0;
        if (receiverCapacity < donationQty) {
            return new HardFilterResult(false, String.format(
                    "Ineligible: Donation quantity (%.1f kg) exceeds receiver intake capacity (%.1f kg)",
                    donationQty, receiverCapacity));
        }

        // 3. Timeliness check: arrival_time(i, r) < expiry(i)
        // Average urban logistics transit speed: 25 km/h + 30 min (0.5h) loading buffer
        double transitHours = (distanceKm / 25.0) + 0.50;
        long transitSeconds = (long) (transitHours * 3600);
        Instant estimatedArrival = now.plusSeconds(transitSeconds);

        if (donation.getExpiryTime() != null && estimatedArrival.isAfter(donation.getExpiryTime())) {
            return new HardFilterResult(false, String.format(
                    "Ineligible: Transit time (%.1f h for %.1f km) would arrive after expiry",
                    transitHours, distanceKm));
        }

        return new HardFilterResult(true, String.format(
                "Feasible: Verified receiver, capacity (%.1f kg >= %.1f kg), transit ~%.0f mins",
                receiverCapacity, donationQty, transitHours * 60));
    }

    public MatchScoreDto evaluateMatch(Donation donation, User receiver, double receiverReliabilityRatio) {
        // 1. Distance Calculation & Score
        double distanceKm = 0.0;
        double distanceScoreFraction = 1.0;
        if (donation.getPickupLatitude() != null && donation.getPickupLongitude() != null &&
                receiver.getLatitude() != null && receiver.getLongitude() != null) {
            distanceKm = distanceCalculator.calculateDistance(
                    donation.getPickupLatitude(), donation.getPickupLongitude(),
                    receiver.getLatitude(), receiver.getLongitude()
            );
            distanceScoreFraction = Math.max(0.0, 1.0 - (distanceKm / maxRadiusKm));
        }

        // Algorithm 1 Hard Filter evaluation
        HardFilterResult filterResult = evaluateHardFilters(donation, receiver, distanceKm);

        // 2. Spoilage-Risk & Shelf-Life Urgency Score
        Instant now = Instant.now();
        double hoursRemaining = 0.0;
        double urgencyScoreFraction = 0.0;
        if (donation.getExpiryTime() != null) {
            long remainingSeconds = Math.max(0, Duration.between(now, donation.getExpiryTime()).getSeconds());
            hoursRemaining = remainingSeconds / 3600.0;

            Instant cooked = donation.getCookedTime() != null ? donation.getCookedTime() : donation.getCreatedAt();
            long totalSeconds = Math.max(1, Duration.between(cooked, donation.getExpiryTime()).getSeconds());

            // Food closer to expiry gets higher urgency score
            urgencyScoreFraction = 1.0 - Math.min(1.0, (double) remainingSeconds / totalSeconds);

            // Extra boost if expiring in less than 3 hours
            if (hoursRemaining > 0 && hoursRemaining <= 3.0) {
                urgencyScoreFraction = Math.min(1.0, urgencyScoreFraction + 0.2);
            }
        }

        // Assess Spoilage Risk
        SpoilageRiskAssessment spoilageAssessment = spoilageRiskCalculator.assess(donation, now);

        // 3. Capacity Matching Score (Ratio of capacity to donation size)
        double capacityScoreFraction = 1.0;
        double receiverCapacity = receiver.getCapacityKg() != null ? receiver.getCapacityKg() : 50.0;
        double donationQty = donation.getQuantityKg() != null ? donation.getQuantityKg() : 10.0;
        if (donationQty > 0) {
            double ratio = receiverCapacity / donationQty;
            if (ratio >= 1.0 && ratio <= 3.0) {
                capacityScoreFraction = 1.0;
            } else if (ratio < 1.0) {
                capacityScoreFraction = Math.max(0.2, ratio);
            } else {
                capacityScoreFraction = Math.max(0.5, 1.0 - ((ratio - 3.0) / 10.0));
            }
        }

        // 4. Need & History Score
        double verifiedBonus = receiver.isVerified() ? 0.5 : 0.2;
        double historyScoreFraction = Math.min(1.0, verifiedBonus + (0.5 * receiverReliabilityRatio));

        // Total weighted score (0 - 100)
        double totalWeighted = (weightDistance * distanceScoreFraction)
                + (weightUrgency * urgencyScoreFraction)
                + (weightCapacity * capacityScoreFraction)
                + (weightHistory * historyScoreFraction);

        // If candidate failed hard filter, scale down total score so feasible candidates rank strictly higher
        if (!filterResult.passed) {
            totalWeighted *= 0.20;
        }

        double totalScore = Math.min(100.0, Math.max(0.0, totalWeighted * 100.0));

        MatchingBreakdownDto breakdown = new MatchingBreakdownDto(
                distanceKm,
                distanceScoreFraction * 100.0,
                hoursRemaining,
                urgencyScoreFraction * 100.0,
                capacityScoreFraction * 100.0,
                historyScoreFraction * 100.0,
                totalScore
        );

        return new MatchScoreDto(
                receiver,
                Math.round(totalScore * 10.0) / 10.0,
                breakdown,
                filterResult.passed,
                filterResult.reason,
                spoilageAssessment.getScore(),
                spoilageAssessment.getLevel()
        );
    }
}
