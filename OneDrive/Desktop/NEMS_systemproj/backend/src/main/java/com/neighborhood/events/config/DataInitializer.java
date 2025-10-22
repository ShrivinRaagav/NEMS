package com.neighborhood.events.config;

import com.neighborhood.events.model.*;
import com.neighborhood.events.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ZoneRepository zoneRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        // Create zones
        Zone downtown = new Zone("Downtown", "Central business and residential district");
        downtown.setPopulation(1200);
        downtown.setAreaSize(new BigDecimal("2.5"));
        zoneRepository.save(downtown);

        Zone suburbs = new Zone("Suburbs", "Residential suburban area");
        suburbs.setPopulation(800);
        suburbs.setAreaSize(new BigDecimal("4.2"));
        zoneRepository.save(suburbs);

        // Create venues
        Venue communityCenter = new Venue();
        communityCenter.setVenueName("Community Center");
        communityCenter.setAddress("123 Main Street");
        communityCenter.setZone(downtown);
        communityCenter.setCapacity(200);
        communityCenter.setDescription("Main community gathering space");
        communityCenter.setAmenities("Projector, Sound System, Kitchen");
        communityCenter.setHourlyRate(new BigDecimal("50.00"));
        communityCenter.setContactPerson("John Manager");
        communityCenter.setContactPhone("555-0123");
        venueRepository.save(communityCenter);

        Venue park = new Venue();
        park.setVenueName("Central Park");
        park.setAddress("456 Park Avenue");
        park.setZone(suburbs);
        park.setCapacity(500);
        park.setDescription("Large outdoor park space");
        park.setAmenities("Pavilion, Playground, BBQ Grills");
        park.setHourlyRate(new BigDecimal("25.00"));
        venueRepository.save(park);

        // Create admin user
        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@neighborhood.com");
        admin.setPasswordHash(passwordEncoder.encode("admin123"));
        admin.setFirstName("System");
        admin.setLastName("Administrator");
        admin.setAddress("123 Admin Street");
        admin.setPhoneNumber("555-0001");
        admin.setRole(UserRole.ADMIN);
        admin.setZone(downtown);
        admin.setEmailVerified(true);
        userRepository.save(admin);

        // Create community manager
        User manager = new User();
        manager.setUsername("manager");
        manager.setEmail("manager@neighborhood.com");
        manager.setPasswordHash(passwordEncoder.encode("manager123"));
        manager.setFirstName("Community");
        manager.setLastName("Manager");
        manager.setAddress("456 Manager Lane");
        manager.setPhoneNumber("555-0002");
        manager.setRole(UserRole.COMMUNITY_MANAGER);
        manager.setZone(downtown);
        manager.setEmailVerified(true);
        userRepository.save(manager);

        // Create event organizer
        User organizer = new User();
        organizer.setUsername("organizer");
        organizer.setEmail("organizer@neighborhood.com");
        organizer.setPasswordHash(passwordEncoder.encode("organizer123"));
        organizer.setFirstName("Event");
        organizer.setLastName("Organizer");
        organizer.setAddress("789 Organizer Road");
        organizer.setPhoneNumber("555-0003");
        organizer.setRole(UserRole.EVENT_ORGANIZER);
        organizer.setZone(suburbs);
        organizer.setEmailVerified(true);
        userRepository.save(organizer);

        // Create resident
        User resident = new User();
        resident.setUsername("resident");
        resident.setEmail("resident@neighborhood.com");
        resident.setPasswordHash(passwordEncoder.encode("resident123"));
        resident.setFirstName("John");
        resident.setLastName("Resident");
        resident.setAddress("321 Resident Street");
        resident.setPhoneNumber("555-0004");
        resident.setRole(UserRole.RESIDENT);
        resident.setZone(downtown);
        resident.setEmailVerified(true);
        userRepository.save(resident);

        // Create sample events
        Event bbqEvent = new Event();
        bbqEvent.setTitle("Community BBQ");
        bbqEvent.setDescription("Join us for our annual community BBQ! Great food, music, and neighbors coming together.");
        bbqEvent.setCategory(EventCategory.SOCIAL);
        bbqEvent.setStartDatetime(LocalDateTime.now().plusDays(7));
        bbqEvent.setEndDatetime(LocalDateTime.now().plusDays(7).plusHours(4));
        bbqEvent.setLocation("Central Park Pavilion");
        bbqEvent.setVenue(park);
        bbqEvent.setOrganizer(organizer);
        bbqEvent.setMaxCapacity(100);
        bbqEvent.setRegistrationDeadline(LocalDateTime.now().plusDays(5));
        bbqEvent.setStatus(EventStatus.APPROVED);
        bbqEvent.setApprovedBy(manager);
        bbqEvent.setApprovalDate(LocalDateTime.now().minusDays(1));
        eventRepository.save(bbqEvent);

        Event bookClub = new Event();
        bookClub.setTitle("Monthly Book Club");
        bookClub.setDescription("This month we're discussing 'The Great Gatsby'. All reading levels welcome!");
        bookClub.setCategory(EventCategory.EDUCATIONAL);
        bookClub.setStartDatetime(LocalDateTime.now().plusDays(14));
        bookClub.setEndDatetime(LocalDateTime.now().plusDays(14).plusHours(2));
        bookClub.setLocation("Community Center - Room A");
        bookClub.setVenue(communityCenter);
        bookClub.setOrganizer(organizer);
        bookClub.setMaxCapacity(25);
        bookClub.setRegistrationDeadline(LocalDateTime.now().plusDays(12));
        bookClub.setStatus(EventStatus.APPROVED);
        bookClub.setApprovedBy(manager);
        bookClub.setApprovalDate(LocalDateTime.now().minusDays(2));
        eventRepository.save(bookClub);

        Event fitnessClass = new Event();
        fitnessClass.setTitle("Morning Yoga Class");
        fitnessClass.setDescription("Start your day with relaxing yoga. Bring your own mat!");
        fitnessClass.setCategory(EventCategory.RECREATIONAL);
        fitnessClass.setStartDatetime(LocalDateTime.now().plusDays(3));
        fitnessClass.setEndDatetime(LocalDateTime.now().plusDays(3).plusHours(1));
        fitnessClass.setLocation("Central Park");
        fitnessClass.setVenue(park);
        fitnessClass.setOrganizer(organizer);
        fitnessClass.setMaxCapacity(30);
        fitnessClass.setRegistrationDeadline(LocalDateTime.now().plusDays(2));
        fitnessClass.setStatus(EventStatus.APPROVED);
        fitnessClass.setApprovedBy(manager);
        fitnessClass.setApprovalDate(LocalDateTime.now().minusHours(12));
        eventRepository.save(fitnessClass);

        System.out.println("Sample data initialized successfully!");
        System.out.println("Login credentials:");
        System.out.println("Admin: admin/admin123");
        System.out.println("Manager: manager/manager123");
        System.out.println("Organizer: organizer/organizer123");
        System.out.println("Resident: resident/resident123");
    }
}