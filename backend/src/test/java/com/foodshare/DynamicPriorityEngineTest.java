package com.foodshare;

import com.foodshare.dto.PriorityBreakdownDto;
import com.foodshare.entity.Donation;
import com.foodshare.entity.StorageCondition;
import com.foodshare.matching.DynamicPriorityEngine;
import com.foodshare.matching.SpoilageRiskCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

public class DynamicPriorityEngineTest {

    private DynamicPriorityEngine priorityEngine;

    @BeforeEach
    public void setup() {
        SpoilageRiskCalculator spoilageRiskCalculator = new SpoilageRiskCalculator(0.50, 0.30, 0.20);
        priorityEngine = new DynamicPriorityEngine(spoilageRiskCalculator);
    }

    @Test
    public void testUrgentDonationRanksHigherThanStableDonation() {
        Instant now = Instant.now();

        // Donation A: Cooked Meals, expires in 1 hour (Critical urgency)
        Donation urgentDonation = new Donation();
        urgentDonation.setTitle("Urgent Hot Buffet");
        urgentDonation.setFoodCategory("Cooked Meals");
        urgentDonation.setStorageCondition(StorageCondition.AMBIENT);
        urgentDonation.setCookedTime(now.minus(3, ChronoUnit.HOURS));
        urgentDonation.setExpiryTime(now.plus(1, ChronoUnit.HOURS));

        // Donation B: Dry packaged lentils, expires in 3 days
        Donation stableDonation = new Donation();
        stableDonation.setTitle("Packaged Grains");
        stableDonation.setFoodCategory("Packaged");
        stableDonation.setStorageCondition(StorageCondition.AMBIENT);
        stableDonation.setCookedTime(now.minus(1, ChronoUnit.DAYS));
        stableDonation.setExpiryTime(now.plus(3, ChronoUnit.DAYS));

        PriorityBreakdownDto urgentPriority = priorityEngine.calculatePriority(urgentDonation, 0.8, 0.8, 0.8, now);
        PriorityBreakdownDto stablePriority = priorityEngine.calculatePriority(stableDonation, 0.5, 0.5, 0.8, now);

        assertTrue(urgentPriority.getTotalScore() > stablePriority.getTotalScore(),
                "Urgent donation must receive a higher priority score than stable donation");
        assertTrue(urgentPriority.getTotalScore() >= 65.0,
                "Urgent donation should be in High/Critical band");
    }
}
