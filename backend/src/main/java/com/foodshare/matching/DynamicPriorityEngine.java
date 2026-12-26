package com.foodshare.matching;

import com.foodshare.dto.PriorityBreakdownDto;
import com.foodshare.entity.Donation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Implements Equation 2 from the research paper:
 * P_i(t) = w_1 * U_i(t) + w_2 * S_i(t) + w_3 * D_i + w_4 * (1 - d_i) + w_5 * A_i
 * where:
 *   w_1 = 0.30 (Urgency from remaining shelf life)
 *   w_2 = 0.25 (Spoilage Risk Index S_i(t))
 *   w_3 = 0.15 (Demand factor among recipients D_i)
 *   w_4 = 0.15 (Normalized proximity factor 1 - d_i)
 *   w_5 = 0.15 (Availability factor of recipients and volunteers A_i)
 * Total weights sum to 1.0. Final score is scaled to 0 - 100.
 */
@Component
public class DynamicPriorityEngine {

    private final SpoilageRiskCalculator spoilageRiskCalculator;

    @Value("${app.priority.weight-urgency:0.30}")
    private double w1 = 0.30;

    @Value("${app.priority.weight-spoilage:0.25}")
    private double w2 = 0.25;

    @Value("${app.priority.weight-demand:0.15}")
    private double w3 = 0.15;

    @Value("${app.priority.weight-proximity:0.15}")
    private double w4 = 0.15;

    @Value("${app.priority.weight-availability:0.15}")
    private double w5 = 0.15;

    public DynamicPriorityEngine(SpoilageRiskCalculator spoilageRiskCalculator) {
        this.spoilageRiskCalculator = spoilageRiskCalculator;
    }

    public PriorityBreakdownDto calculatePriority(Donation donation) {
        return calculatePriority(donation, 0.70, 0.80, 0.75, Instant.now());
    }

    public PriorityBreakdownDto calculatePriority(Donation donation, double demandFactor,
                                                  double proximityFactor, double availabilityFactor,
                                                  Instant now) {
        if (donation == null) {
            return new PriorityBreakdownDto(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, "LOW");
        }

        // 1. Urgency factor U_i(t) = 1 - (tau_i(t) / T_i)
        double urgency = 1.0;
        if (donation.getExpiryTime() != null) {
            long remainingSeconds = Math.max(0, Duration.between(now, donation.getExpiryTime()).getSeconds());
            Instant cooked = donation.getCookedTime() != null ? donation.getCookedTime() :
                    (donation.getCreatedAt() != null ? donation.getCreatedAt() : now.minus(Duration.ofHours(2)));
            long totalSeconds = Math.max(60, Duration.between(cooked, donation.getExpiryTime()).getSeconds());

            double ratio = (double) remainingSeconds / totalSeconds;
            urgency = Math.max(0.0, Math.min(1.0, 1.0 - ratio));

            if (now.isAfter(donation.getExpiryTime())) {
                urgency = 1.0;
            }
        }

        // 2. Spoilage risk S_i(t)
        SpoilageRiskAssessment assessment = spoilageRiskCalculator.assess(donation, now);
        double spoilageRisk = assessment.getScore();

        // 3. Demand Factor D_i
        // Highly consumed food categories receive higher demand weighting
        double d = Math.max(0.0, Math.min(1.0, demandFactor));
        if (donation.getFoodCategory() != null && donation.getFoodCategory().equalsIgnoreCase("Cooked Meals")) {
            d = Math.min(1.0, d + 0.10);
        }

        // 4. Proximity factor (1 - d_i)
        double p = Math.max(0.0, Math.min(1.0, proximityFactor));

        // 5. Availability factor A_i
        double a = Math.max(0.0, Math.min(1.0, availabilityFactor));

        // Composite Weighted Priority: P_i(t) in [0.0, 1.0]
        double priorityFraction = (w1 * urgency)
                + (w2 * spoilageRisk)
                + (w3 * d)
                + (w4 * p)
                + (w5 * a);

        double totalScore = Math.max(0.0, Math.min(100.0, priorityFraction * 100.0));

        // Priority Band classification
        String band;
        if (totalScore >= 75.0) {
            band = "CRITICAL";
        } else if (totalScore >= 55.0) {
            band = "HIGH";
        } else if (totalScore >= 35.0) {
            band = "MEDIUM";
        } else {
            band = "LOW";
        }

        return new PriorityBreakdownDto(totalScore, urgency, spoilageRisk, d, p, a, band);
    }
}
