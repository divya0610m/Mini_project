package com.foodshare;

import com.foodshare.dto.MatchScoreDto;
import com.foodshare.entity.Donation;
import com.foodshare.entity.Role;
import com.foodshare.entity.User;
import com.foodshare.matching.HaversineDistanceCalculator;
import com.foodshare.matching.MatchingEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

public class MatchingEngineTest {

    private MatchingEngine matchingEngine;
    private HaversineDistanceCalculator distanceCalculator;

    @BeforeEach
    public void setup() {
        distanceCalculator = new HaversineDistanceCalculator();
        matchingEngine = new MatchingEngine(distanceCalculator);
        ReflectionTestUtils.setField(matchingEngine, "maxRadiusKm", 25.0);
        ReflectionTestUtils.setField(matchingEngine, "weightDistance", 0.35);
        ReflectionTestUtils.setField(matchingEngine, "weightUrgency", 0.30);
        ReflectionTestUtils.setField(matchingEngine, "weightCapacity", 0.20);
        ReflectionTestUtils.setField(matchingEngine, "weightHistory", 0.15);
    }

    @Test
    public void testHaversineDistanceCalculation() {
        // Distance between two points in Bengaluru (~5.7 km)
        double lat1 = 12.9716, lon1 = 77.5946; // MG Road
        double lat2 = 12.9352, lon2 = 77.6245; // Koramangala
        double dist = distanceCalculator.calculateDistance(lat1, lon1, lat2, lon2);
        assertTrue(dist > 4.5 && dist < 6.5, "Expected distance around 5.7 km, got: " + dist);
    }

    @Test
    public void testMatchingScoreHighForNearbyVerifiedReceiver() {
        Donation donation = new Donation();
        donation.setQuantityKg(20.0);
        donation.setPickupLatitude(12.9716);
        donation.setPickupLongitude(77.5946);
        donation.setCookedTime(Instant.now().minus(2, ChronoUnit.HOURS));
        donation.setExpiryTime(Instant.now().plus(2, ChronoUnit.HOURS)); // Urgent

        User receiver = new User();
        receiver.setId(10L);
        receiver.setFullName("Nearby Hope Shelter");
        receiver.setRole(Role.ROLE_RECEIVER);
        receiver.setLatitude(12.9750);
        receiver.setLongitude(77.5970); // Very close (< 1 km)
        receiver.setCapacityKg(40.0); // Ratio = 2.0 (ideal)
        receiver.setVerified(true);

        MatchScoreDto match = matchingEngine.evaluateMatch(donation, receiver, 0.95);

        assertNotNull(match);
        assertTrue(match.getTotalScore() >= 80.0, "Total score should be high (>80) for nearby verified receiver with ideal capacity");
        assertNotNull(match.getBreakdown());
        assertTrue(match.getBreakdown().getDistanceKm() < 2.0);
        assertTrue(match.getBreakdown().getUrgencyScore() >= 60.0);
    }

    @Test
    public void testMatchingScoreZeroDistancePenaltyForFarReceiver() {
        Donation donation = new Donation();
        donation.setQuantityKg(20.0);
        donation.setPickupLatitude(12.9716);
        donation.setPickupLongitude(77.5946);
        donation.setCookedTime(Instant.now().minus(2, ChronoUnit.HOURS));
        donation.setExpiryTime(Instant.now().plus(8, ChronoUnit.HOURS));

        User farReceiver = new User();
        farReceiver.setId(20L);
        farReceiver.setLatitude(13.5000);
        farReceiver.setLongitude(78.5000); // Over 100 km away
        farReceiver.setCapacityKg(50.0);
        farReceiver.setVerified(true);

        MatchScoreDto match = matchingEngine.evaluateMatch(donation, farReceiver, 0.5);

        assertEquals(0.0, match.getBreakdown().getDistanceScore(), 0.01, "Distance score should be 0 when beyond max radius");
    }
}
