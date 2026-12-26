package com.foodshare;

import com.foodshare.dto.MatchScoreDto;
import com.foodshare.entity.Donation;
import com.foodshare.entity.Role;
import com.foodshare.entity.StorageCondition;
import com.foodshare.entity.User;
import com.foodshare.matching.HaversineDistanceCalculator;
import com.foodshare.matching.MatchingEngine;
import com.foodshare.matching.SpoilageRiskCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

public class Algorithm1HardFilterTest {

    private MatchingEngine matchingEngine;
    private HaversineDistanceCalculator distanceCalculator;

    @BeforeEach
    public void setup() {
        distanceCalculator = new HaversineDistanceCalculator();
        SpoilageRiskCalculator spoilageRiskCalculator = new SpoilageRiskCalculator(0.50, 0.30, 0.20);
        matchingEngine = new MatchingEngine(distanceCalculator, spoilageRiskCalculator);
    }

    @Test
    public void testUnverifiedReceiverFailsHardFilter() {
        Donation donation = new Donation();
        donation.setQuantityKg(15.0);
        donation.setPickupLatitude(12.9716);
        donation.setPickupLongitude(77.5946);
        donation.setCookedTime(Instant.now().minus(2, ChronoUnit.HOURS));
        donation.setExpiryTime(Instant.now().plus(4, ChronoUnit.HOURS));
        donation.setStorageCondition(StorageCondition.AMBIENT);

        User unverifiedReceiver = new User();
        unverifiedReceiver.setVerified(false); // Unverified!
        unverifiedReceiver.setCapacityKg(50.0);
        unverifiedReceiver.setLatitude(12.9720);
        unverifiedReceiver.setLongitude(77.5950);

        MatchScoreDto match = matchingEngine.evaluateMatch(donation, unverifiedReceiver, 0.8);

        assertFalse(match.isEligible(), "Unverified receiver must fail hard filter");
        assertTrue(match.getFeasibilityReason().contains("verification"));
    }

    @Test
    public void testInsufficientCapacityFailsHardFilter() {
        Donation donation = new Donation();
        donation.setQuantityKg(50.0); // 50 kg batch
        donation.setPickupLatitude(12.9716);
        donation.setPickupLongitude(77.5946);
        donation.setCookedTime(Instant.now().minus(2, ChronoUnit.HOURS));
        donation.setExpiryTime(Instant.now().plus(4, ChronoUnit.HOURS));
        donation.setStorageCondition(StorageCondition.AMBIENT);

        User smallReceiver = new User();
        smallReceiver.setVerified(true);
        smallReceiver.setCapacityKg(20.0); // Only 20 kg capacity < 50 kg!
        smallReceiver.setLatitude(12.9720);
        smallReceiver.setLongitude(77.5950);

        MatchScoreDto match = matchingEngine.evaluateMatch(donation, smallReceiver, 0.8);

        assertFalse(match.isEligible(), "Receiver with insufficient capacity must fail hard filter");
        assertTrue(match.getFeasibilityReason().contains("exceeds receiver intake capacity"));
    }

    @Test
    public void testTransitTimeAfterExpiryFailsHardFilter() {
        Donation donation = new Donation();
        donation.setQuantityKg(10.0);
        donation.setPickupLatitude(12.9716);
        donation.setPickupLongitude(77.5946);
        donation.setCookedTime(Instant.now().minus(3, ChronoUnit.HOURS));
        donation.setExpiryTime(Instant.now().plus(20, ChronoUnit.MINUTES)); // Expires in 20 mins
        donation.setStorageCondition(StorageCondition.AMBIENT);

        User farReceiver = new User();
        farReceiver.setVerified(true);
        farReceiver.setCapacityKg(50.0);
        farReceiver.setLatitude(13.2000); // ~26 km away => transit > 1 hour
        farReceiver.setLongitude(77.7000);

        MatchScoreDto match = matchingEngine.evaluateMatch(donation, farReceiver, 0.8);

        assertFalse(match.isEligible(), "Receiver too far to reach before expiry must fail hard filter");
        assertTrue(match.getFeasibilityReason().contains("Transit time"));
    }

    @Test
    public void testFeasibleReceiverPassesHardFilterWithHighMatchScore() {
        Donation donation = new Donation();
        donation.setQuantityKg(15.0);
        donation.setPickupLatitude(12.9716);
        donation.setPickupLongitude(77.5946);
        donation.setCookedTime(Instant.now().minus(2, ChronoUnit.HOURS));
        donation.setExpiryTime(Instant.now().plus(3, ChronoUnit.HOURS));
        donation.setStorageCondition(StorageCondition.REFRIGERATED);

        User verifiedReceiver = new User();
        verifiedReceiver.setVerified(true);
        verifiedReceiver.setCapacityKg(50.0);
        verifiedReceiver.setLatitude(12.9750); // < 1 km away
        verifiedReceiver.setLongitude(77.5970);

        MatchScoreDto match = matchingEngine.evaluateMatch(donation, verifiedReceiver, 0.9);

        assertTrue(match.isEligible(), "Feasible verified receiver must pass hard filter");
        assertTrue(match.getTotalScore() >= 75.0, "Total score should be high for nearby verified receiver");
    }
}
