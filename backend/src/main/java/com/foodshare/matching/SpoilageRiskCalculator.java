package com.foodshare.matching;

import com.foodshare.entity.Donation;
import com.foodshare.entity.StorageCondition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Implements Equation 1 from the research paper:
 * S_i(t) = alpha * (1 - tau_i(t) / T_i) + beta * pi_i + gamma * sigma_i
 * where:
 *   alpha = 0.50 (Remaining shelf-life urgency weight)
 *   beta  = 0.30 (Food perishability weight)
 *   gamma = 0.20 (Storage condition weight)
 */
@Component
public class SpoilageRiskCalculator {

    @Value("${app.spoilage.alpha:0.50}")
    private double alpha = 0.50;

    @Value("${app.spoilage.beta:0.30}")
    private double beta = 0.30;

    @Value("${app.spoilage.gamma:0.20}")
    private double gamma = 0.20;

    public SpoilageRiskCalculator() {}

    public SpoilageRiskCalculator(double alpha, double beta, double gamma) {
        this.alpha = alpha;
        this.beta = beta;
        this.gamma = gamma;
    }

    /**
     * Determines perishability factor pi_i based on food category.
     */
    public double getPerishabilityFactor(String category) {
        if (category == null) return 0.50;
        String cat = category.trim().toLowerCase();
        if (cat.contains("cooked") || cat.contains("meal") || cat.contains("buffet")) {
            return 0.90;
        } else if (cat.contains("dairy") || cat.contains("milk") || cat.contains("cheese") || cat.contains("paneer")) {
            return 0.85;
        } else if (cat.contains("produce") || cat.contains("fruit") || cat.contains("vegetable") || cat.contains("salad")) {
            return 0.70;
        } else if (cat.contains("bakery") || cat.contains("bread") || cat.contains("pastry")) {
            return 0.50;
        } else if (cat.contains("packaged") || cat.contains("canned") || cat.contains("dry") || cat.contains("grain")) {
            return 0.20;
        }
        return 0.50;
    }

    /**
     * Determines storage condition factor sigma_i.
     * Ambient storage increases risk; refrigeration and freezing reduce it.
     */
    public double getStorageFactor(StorageCondition condition) {
        if (condition == null) return 0.85; // default to ambient
        switch (condition) {
            case AMBIENT:
                return 0.85;
            case HOT_HELD:
                return 0.40;
            case REFRIGERATED:
                return 0.35;
            case FROZEN:
                return 0.10;
            default:
                return 0.85;
        }
    }

    /**
     * Calculates the Spoilage Risk Assessment for a donation at the current instant.
     */
    public SpoilageRiskAssessment assess(Donation donation) {
        return assess(donation, Instant.now());
    }

    public SpoilageRiskAssessment assess(Donation donation, Instant now) {
        if (donation == null) {
            return new SpoilageRiskAssessment(0.50, "MODERATE", "No donation data available", 0.5, 0.5, 0.5);
        }

        // 1. Calculate time urgency factor: 1 - (tau / T)
        double timeUrgency = 1.0;
        long remainingMinutes = 0;
        if (donation.getExpiryTime() != null) {
            long remainingSeconds = Math.max(0, Duration.between(now, donation.getExpiryTime()).getSeconds());
            remainingMinutes = remainingSeconds / 60;

            Instant cooked = donation.getCookedTime() != null ? donation.getCookedTime() :
                    (donation.getCreatedAt() != null ? donation.getCreatedAt() : now.minus(Duration.ofHours(2)));
            long totalSeconds = Math.max(60, Duration.between(cooked, donation.getExpiryTime()).getSeconds());

            double ratio = (double) remainingSeconds / totalSeconds;
            timeUrgency = Math.max(0.0, Math.min(1.0, 1.0 - ratio));

            // If past expiry, risk urgency is maximum
            if (now.isAfter(donation.getExpiryTime())) {
                timeUrgency = 1.0;
            }
        }

        // 2. Perishability factor pi_i
        double perishability = getPerishabilityFactor(donation.getFoodCategory());

        // 3. Storage condition factor sigma_i
        double storage = getStorageFactor(donation.getStorageCondition());

        // 4. Normalized combination: S_i(t) = alpha * timeUrgency + beta * perishability + gamma * storage
        double score = (alpha * timeUrgency) + (beta * perishability) + (gamma * storage);
        score = Math.max(0.0, Math.min(1.0, score));

        // 5. Categorize into risk band
        String level;
        if (score >= 0.70) {
            level = "HIGH";
        } else if (score >= 0.40) {
            level = "MODERATE";
        } else {
            level = "LOW";
        }

        // 6. Generate human-readable explainable reason
        String reason = buildExplanation(donation, score, level, timeUrgency, perishability, storage, remainingMinutes);

        return new SpoilageRiskAssessment(score, level, reason, timeUrgency, perishability, storage);
    }

    private String buildExplanation(Donation donation, double score, String level,
                                     double timeUrgency, double perishability, double storage, long remainingMinutes) {
        StringBuilder sb = new StringBuilder();
        if (remainingMinutes <= 0) {
            sb.append("Expired: Safe consumption time has elapsed. ");
        } else if (remainingMinutes < 120) {
            sb.append("Critical shelf life (").append(remainingMinutes).append(" mins left). ");
        } else if (remainingMinutes < 360) {
            sb.append("Urgent shelf life (~").append(remainingMinutes / 60).append("h remaining). ");
        } else {
            sb.append("Stable shelf life (").append(remainingMinutes / 60).append("h remaining). ");
        }

        if (perishability >= 0.85) {
            sb.append("Highly perishable (").append(donation.getFoodCategory() != null ? donation.getFoodCategory() : "Food").append("). ");
        } else if (perishability >= 0.50) {
            sb.append("Moderate perishability. ");
        } else {
            sb.append("Low perishability shelf-stable item. ");
        }

        StorageCondition cond = donation.getStorageCondition() != null ? donation.getStorageCondition() : StorageCondition.AMBIENT;
        if (cond == StorageCondition.AMBIENT && perishability > 0.6) {
            sb.append("Stored at ambient temperature (accelerates spoilage).");
        } else if (cond == StorageCondition.HOT_HELD) {
            sb.append("Maintained in hot-held thermal containers.");
        } else if (cond == StorageCondition.REFRIGERATED) {
            sb.append("Chilled/refrigerated storage preserves safety.");
        } else if (cond == StorageCondition.FROZEN) {
            sb.append("Frozen storage guarantees maximum preservation.");
        } else {
            sb.append("Ambient packaging.");
        }

        return sb.toString().trim();
    }
}
