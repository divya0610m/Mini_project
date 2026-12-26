package com.foodshare;

import com.foodshare.entity.Donation;
import com.foodshare.entity.StorageCondition;
import com.foodshare.matching.SpoilageRiskAssessment;
import com.foodshare.matching.SpoilageRiskCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

public class SpoilageRiskCalculatorTest {

    private SpoilageRiskCalculator calculator;

    @BeforeEach
    public void setup() {
        calculator = new SpoilageRiskCalculator(0.50, 0.30, 0.20);
    }

    @Test
    public void testHighRiskForUrgentCookedMealsInAmbientStorage() {
        Donation donation = new Donation();
        donation.setTitle("Buffet Curries");
        donation.setFoodCategory("Cooked Meals");
        donation.setStorageCondition(StorageCondition.AMBIENT);
        // Cooked 4 hours ago, expires in 30 minutes (tau = 30m, T = 4.5h => urgency ~ 0.889)
        Instant now = Instant.now();
        donation.setCookedTime(now.minus(4, ChronoUnit.HOURS));
        donation.setExpiryTime(now.plus(30, ChronoUnit.MINUTES));

        SpoilageRiskAssessment assessment = calculator.assess(donation, now);

        // Perishability for cooked meals = 0.90, Storage ambient = 0.85
        // S = 0.50 * urgency + 0.30 * 0.90 + 0.20 * 0.85 >= 0.70 => HIGH
        assertTrue(assessment.getScore() >= 0.70, "Score should be >= 0.70, was: " + assessment.getScore());
        assertEquals("HIGH", assessment.getLevel());
        assertTrue(assessment.getReason().contains("Critical") || assessment.getReason().contains("Urgent"));
    }

    @Test
    public void testLowRiskForPackagedDryGoodsInChilledOrAmbientStorage() {
        Donation donation = new Donation();
        donation.setTitle("Rice and Lentils Bags");
        donation.setFoodCategory("Packaged");
        donation.setStorageCondition(StorageCondition.AMBIENT);
        // Cooked/packaged yesterday, expires in 5 days
        Instant now = Instant.now();
        donation.setCookedTime(now.minus(1, ChronoUnit.DAYS));
        donation.setExpiryTime(now.plus(5, ChronoUnit.DAYS));

        SpoilageRiskAssessment assessment = calculator.assess(donation, now);

        // Perishability for packaged = 0.20
        // Urgency is low (~0.16)
        assertTrue(assessment.getScore() < 0.45, "Score should be low, was: " + assessment.getScore());
        assertEquals("LOW", assessment.getLevel());
    }

    @Test
    public void testRefrigerationReducesSpoilageRisk() {
        Instant now = Instant.now();
        Instant cooked = now.minus(2, ChronoUnit.HOURS);
        Instant expiry = now.plus(4, ChronoUnit.HOURS);

        Donation ambientDonation = new Donation();
        ambientDonation.setFoodCategory("Dairy");
        ambientDonation.setStorageCondition(StorageCondition.AMBIENT);
        ambientDonation.setCookedTime(cooked);
        ambientDonation.setExpiryTime(expiry);

        Donation chilledDonation = new Donation();
        chilledDonation.setFoodCategory("Dairy");
        chilledDonation.setStorageCondition(StorageCondition.REFRIGERATED);
        chilledDonation.setCookedTime(cooked);
        chilledDonation.setExpiryTime(expiry);

        SpoilageRiskAssessment ambientAssessment = calculator.assess(ambientDonation, now);
        SpoilageRiskAssessment chilledAssessment = calculator.assess(chilledDonation, now);

        assertTrue(chilledAssessment.getScore() < ambientAssessment.getScore(),
                "Refrigeration should strictly lower the spoilage risk score");
    }
}
