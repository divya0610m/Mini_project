package com.foodshare.config;

import com.foodshare.entity.*;
import com.foodshare.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final DonationRepository donationRepository;
    private final FoodRequestRepository foodRequestRepository;
    private final VolunteerTaskRepository volunteerTaskRepository;
    private final FeedbackRepository feedbackRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           DonationRepository donationRepository,
                           FoodRequestRepository foodRequestRepository,
                           VolunteerTaskRepository volunteerTaskRepository,
                           FeedbackRepository feedbackRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.donationRepository = donationRepository;
        this.foodRequestRepository = foodRequestRepository;
        this.volunteerTaskRepository = volunteerTaskRepository;
        this.feedbackRepository = feedbackRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already contains data, skipping seed.");
            return;
        }

        log.info("Seeding demo users and initial food redistribution data...");

        // 1. Create Users
        User admin = new User(null, "admin@demo.com", passwordEncoder.encode("Password123!"),
                "Admin System", Role.ROLE_ADMIN, "+91-9876543210", "FoodShare HQ",
                12.9716, 77.5946, "100 MG Road, Bengaluru", true, null);

        User donor1 = new User(null, "donor@demo.com", passwordEncoder.encode("Password123!"),
                "Chef Vikram Patel", Role.ROLE_DONOR, "+91-9876501234", "Grand Hyatt Banquet",
                12.9716, 77.5946, "Hyatt Palace, MG Road, Bengaluru", true, null);

        User donor2 = new User(null, "donor2@demo.com", passwordEncoder.encode("Password123!"),
                "Sarah Jenkins", Role.ROLE_DONOR, "+91-9876505678", "Fresh Choice Mart",
                12.9352, 77.6245, "5th Block, Koramangala, Bengaluru", true, null);

        User ngo1 = new User(null, "ngo@demo.com", passwordEncoder.encode("Password123!"),
                "Sister Teresa Mary", Role.ROLE_RECEIVER, "+91-9876512345", "Hope Community Kitchen",
                12.9780, 77.6000, "12 Richmond Town, Bengaluru", true, 120.0);

        User ngo2 = new User(null, "ngo2@demo.com", passwordEncoder.encode("Password123!"),
                "Rajesh Nambiar", Role.ROLE_RECEIVER, "+91-9876523456", "Akshaya Shelter Home",
                12.9550, 77.6400, "77 Indiranagar 100ft Road, Bengaluru", false, 60.0);

        User volunteer1 = new User(null, "volunteer@demo.com", passwordEncoder.encode("Password123!"),
                "Alex Kumar", Role.ROLE_VOLUNTEER, "+91-9876534567", "Community Relief Drivers",
                12.9700, 77.5900, "Residency Road, Bengaluru", true, null);

        User volunteer2 = new User(null, "volunteer2@demo.com", passwordEncoder.encode("Password123!"),
                "Priya Sharma", Role.ROLE_VOLUNTEER, "+91-9876545678", "Green Earth Volunteers",
                12.9300, 77.6200, "Koramangala 3rd Block, Bengaluru", true, null);

        userRepository.save(admin);
        donor1 = userRepository.save(donor1);
        donor2 = userRepository.save(donor2);
        ngo1 = userRepository.save(ngo1);
        ngo2 = userRepository.save(ngo2);
        volunteer1 = userRepository.save(volunteer1);
        volunteer2 = userRepository.save(volunteer2);

        Instant now = Instant.now();

        // 2. Donation 1: AVAILABLE - Hot Buffet Meals (expiring in 4 hours)
        Donation d1 = new Donation();
        d1.setDonor(donor1);
        d1.setTitle("Hot Buffet Meals (Rice, Paneer Butter Masala & Dal)");
        d1.setDescription("Freshly cooked banquet surplus from a corporate luncheon. Packed in sanitized stainless steel thermal trays.");
        d1.setFoodCategory("Cooked Meals");
        d1.setQuantityKg(24.0);
        d1.setEstimatedServings(60);
        d1.setIsVegetarian(true);
        d1.setPackagingType("Thermal Food Containers");
        d1.setStorageCondition(StorageCondition.HOT_HELD);
        d1.setCookedTime(now.minus(2, ChronoUnit.HOURS));
        d1.setExpiryTime(now.plus(4, ChronoUnit.HOURS));
        d1.setPickupAddress(donor1.getAddress());
        d1.setPickupLatitude(donor1.getLatitude());
        d1.setPickupLongitude(donor1.getLongitude());
        d1.setStatus(DonationStatus.AVAILABLE);
        d1.setContactPhone(donor1.getPhone());
        donationRepository.save(d1);

        // 3. Donation 2: AVAILABLE - Urgent Artisanal Bakery Surplus (expiring in 2 hours)
        Donation d2 = new Donation();
        d2.setDonor(donor2);
        d2.setTitle("Fresh Bakery Assortment (Artisan Breads & Croissants)");
        d2.setDescription("Day-fresh baguettes, multigrain loaves, and savory brioche baked this morning.");
        d2.setFoodCategory("Bakery");
        d2.setQuantityKg(12.5);
        d2.setEstimatedServings(35);
        d2.setIsVegetarian(true);
        d2.setPackagingType("Paper Crates");
        d2.setStorageCondition(StorageCondition.AMBIENT);
        d2.setCookedTime(now.minus(5, ChronoUnit.HOURS));
        d2.setExpiryTime(now.plus(2, ChronoUnit.HOURS));
        d2.setPickupAddress(donor2.getAddress());
        d2.setPickupLatitude(donor2.getLatitude());
        d2.setPickupLongitude(donor2.getLongitude());
        d2.setStatus(DonationStatus.AVAILABLE);
        d2.setContactPhone(donor2.getPhone());
        donationRepository.save(d2);

        // 4. Donation 3: REQUESTED - Mixed Fresh Vegetable Sandwiches & Fruit Packs
        Donation d3 = new Donation();
        d3.setDonor(donor1);
        d3.setTitle("Gourmet Sandwiches & Cut Fruit Boxes");
        d3.setDescription("Boxed lunches untouched from hotel conference break. Individually sealed.");
        d3.setFoodCategory("Packaged");
        d3.setQuantityKg(18.0);
        d3.setEstimatedServings(45);
        d3.setIsVegetarian(true);
        d3.setPackagingType("Individual Meal Boxes");
        d3.setStorageCondition(StorageCondition.REFRIGERATED);
        d3.setCookedTime(now.minus(3, ChronoUnit.HOURS));
        d3.setExpiryTime(now.plus(5, ChronoUnit.HOURS));
        d3.setPickupAddress(donor1.getAddress());
        d3.setPickupLatitude(donor1.getLatitude());
        d3.setPickupLongitude(donor1.getLongitude());
        d3.setStatus(DonationStatus.REQUESTED);
        d3.setContactPhone(donor1.getPhone());
        d3 = donationRepository.save(d3);

        FoodRequest req1 = new FoodRequest();
        req1.setDonation(d3);
        req1.setReceiver(ngo1);
        req1.setStatus(RequestStatus.PENDING);
        req1.setRequestedServings(45);
        req1.setReceiverNotes("We have an evening meal drive for 50 shelter children ready today.");
        req1.setMatchScore(91.5);
        foodRequestRepository.save(req1);

        // 5. Donation 4: ACCEPTED - Awaiting volunteer pickup
        Donation d4 = new Donation();
        d4.setDonor(donor2);
        d4.setTitle("Organic Fresh Vegetables & Fruit Crates");
        d4.setDescription("Surplus apples, carrots, potatoes, and spinach in good condition.");
        d4.setFoodCategory("Produce");
        d4.setQuantityKg(35.0);
        d4.setEstimatedServings(85);
        d4.setIsVegetarian(true);
        d4.setPackagingType("Wooden Crates");
        d4.setStorageCondition(StorageCondition.AMBIENT);
        d4.setCookedTime(now.minus(6, ChronoUnit.HOURS));
        d4.setExpiryTime(now.plus(8, ChronoUnit.HOURS));
        d4.setPickupAddress(donor2.getAddress());
        d4.setPickupLatitude(donor2.getLatitude());
        d4.setPickupLongitude(donor2.getLongitude());
        d4.setStatus(DonationStatus.ACCEPTED);
        d4.setContactPhone(donor2.getPhone());
        donationRepository.save(d4);

        // 6. Donation 5: PICKED UP - Active volunteer in transit
        Donation d5 = new Donation();
        d5.setDonor(donor1);
        d5.setTitle("Chicken Biryani & Raita (Hot Catering)");
        d5.setDescription("Prepared for evening gala with surplus portions maintained under temperature control.");
        d5.setFoodCategory("Cooked Meals");
        d5.setQuantityKg(30.0);
        d5.setEstimatedServings(75);
        d5.setIsVegetarian(false);
        d5.setPackagingType("Sealed Foil Containers");
        d5.setStorageCondition(StorageCondition.HOT_HELD);
        d5.setCookedTime(now.minus(2, ChronoUnit.HOURS));
        d5.setExpiryTime(now.plus(4, ChronoUnit.HOURS));
        d5.setPickupAddress(donor1.getAddress());
        d5.setPickupLatitude(donor1.getLatitude());
        d5.setPickupLongitude(donor1.getLongitude());
        d5.setStatus(DonationStatus.PICKED_UP);
        d5.setContactPhone(donor1.getPhone());
        d5 = donationRepository.save(d5);

        VolunteerTask t5 = new VolunteerTask();
        t5.setDonation(d5);
        t5.setVolunteer(volunteer1);
        t5.setTaskStatus(TaskStatus.PICKED_UP);
        t5.setAssignedAt(now.minus(30, ChronoUnit.MINUTES));
        t5.setPickedUpAt(now.minus(10, ChronoUnit.MINUTES));
        t5.setDeliveryNotes("Loaded into temperature-controlled food transport bags. Heading to Hope Community Kitchen.");
        volunteerTaskRepository.save(t5);

        // 7. Donation 6: DELIVERED - Completed successfully with feedback
        Donation d6 = new Donation();
        d6.setDonor(donor1);
        d6.setTitle("Vegetable Pulao & Lentil Soup");
        d6.setDescription("Lunch conference surplus successfully received and distributed.");
        d6.setFoodCategory("Cooked Meals");
        d6.setQuantityKg(40.0);
        d6.setEstimatedServings(100);
        d6.setIsVegetarian(true);
        d6.setPackagingType("Thermal Boxes");
        d6.setStorageCondition(StorageCondition.HOT_HELD);
        d6.setCookedTime(now.minus(1, ChronoUnit.DAYS));
        d6.setExpiryTime(now.minus(18, ChronoUnit.HOURS));
        d6.setPickupAddress(donor1.getAddress());
        d6.setPickupLatitude(donor1.getLatitude());
        d6.setPickupLongitude(donor1.getLongitude());
        d6.setStatus(DonationStatus.DELIVERED);
        d6.setContactPhone(donor1.getPhone());
        d6 = donationRepository.save(d6);

        FoodRequest req2 = new FoodRequest();
        req2.setDonation(d6);
        req2.setReceiver(ngo1);
        req2.setStatus(RequestStatus.ACCEPTED);
        req2.setRequestedServings(100);
        req2.setReceiverNotes("Midday shelter lunch for 100 vulnerable community members.");
        req2.setMatchScore(94.0);
        req2.setRequestedAt(now.minus(23, ChronoUnit.HOURS));
        req2.setRespondedAt(now.minus(22, ChronoUnit.HOURS));
        foodRequestRepository.save(req2);

        VolunteerTask t6 = new VolunteerTask();
        t6.setDonation(d6);
        t6.setVolunteer(volunteer1);
        t6.setTaskStatus(TaskStatus.DELIVERED);
        t6.setAssignedAt(now.minus(22, ChronoUnit.HOURS));
        t6.setPickedUpAt(now.minus(21, ChronoUnit.HOURS));
        t6.setDeliveredAt(now.minus(20, ChronoUnit.HOURS));
        t6.setDeliveryNotes("Delivered on time in hot and hygienic condition.");
        volunteerTaskRepository.save(t6);

        Feedback fb1 = new Feedback();
        fb1.setDonation(d6);
        fb1.setFromUser(ngo1);
        fb1.setToUser(donor1);
        fb1.setRating(5);
        fb1.setComments("Outstanding quality and packaging! Fed 100 shelter residents warmly. Thank you!");
        feedbackRepository.save(fb1);

        Feedback fb2 = new Feedback();
        fb2.setDonation(d6);
        fb2.setFromUser(ngo1);
        fb2.setToUser(volunteer1);
        fb2.setRating(5);
        fb2.setComments("Alex was punctual, courteous, and handled the food containers with great care.");
        feedbackRepository.save(fb2);

        log.info("Demo data seeding completed successfully!");
    }
}
