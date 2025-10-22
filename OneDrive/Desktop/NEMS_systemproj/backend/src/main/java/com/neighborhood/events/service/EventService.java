package com.neighborhood.events.service;

import com.neighborhood.events.dto.EventDto;
import com.neighborhood.events.model.*;
import com.neighborhood.events.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@Transactional
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Autowired
    private EventRegistrationRepository registrationRepository;

    public EventDto createEvent(EventDto eventDto, Long organizerId) {
        // Validate dates
        if (eventDto.getStartDatetime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Event start date must be in the future");
        }
        
        if (eventDto.getEndDatetime().isBefore(eventDto.getStartDatetime()) || 
            eventDto.getEndDatetime().equals(eventDto.getStartDatetime())) {
            throw new RuntimeException("Event end date must be after start date");
        }
        
        if (eventDto.getRegistrationDeadline() != null && 
            eventDto.getRegistrationDeadline().isAfter(eventDto.getStartDatetime())) {
            throw new RuntimeException("Registration deadline must be before event start date");
        }
        
        if (eventDto.getMaxCapacity() <= 0) {
            throw new RuntimeException("Event capacity must be greater than 0");
        }

        Event event = new Event();
        event.setTitle(eventDto.getTitle());
        event.setDescription(eventDto.getDescription());
        event.setCategory(eventDto.getCategory());
        event.setStartDatetime(eventDto.getStartDatetime());
        event.setEndDatetime(eventDto.getEndDatetime());
        event.setLocation(eventDto.getLocation());
        event.setMaxCapacity(eventDto.getMaxCapacity());
        event.setRegistrationDeadline(eventDto.getRegistrationDeadline());
        event.setIsRecurring(eventDto.getIsRecurring() != null ? eventDto.getIsRecurring() : false);
        event.setRecurrencePattern(eventDto.getRecurrencePattern());

        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));
        event.setOrganizer(organizer);

        if (eventDto.getVenueId() != null) {
            venueRepository.findById(eventDto.getVenueId()).ifPresent(event::setVenue);
        }

        // Set initial status - all events start as DRAFT
        event.setStatus(EventStatus.DRAFT);

        Event savedEvent = eventRepository.save(event);
        return convertToDto(savedEvent);
    }

    public EventDto updateEvent(Long id, EventDto eventDto) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        // Validate dates
        if (eventDto.getEndDatetime().isBefore(eventDto.getStartDatetime()) || 
            eventDto.getEndDatetime().equals(eventDto.getStartDatetime())) {
            throw new RuntimeException("Event end date must be after start date");
        }
        
        if (eventDto.getRegistrationDeadline() != null && 
            eventDto.getRegistrationDeadline().isAfter(eventDto.getStartDatetime())) {
            throw new RuntimeException("Registration deadline must be before event start date");
        }
        
        if (eventDto.getMaxCapacity() <= 0) {
            throw new RuntimeException("Event capacity must be greater than 0");
        }
        
        // Check if reducing capacity below current registrations
        Integer currentRegistrations = registrationRepository.countRegisteredByEventId(id);
        if (eventDto.getMaxCapacity() < currentRegistrations) {
            throw new RuntimeException("Cannot reduce capacity below current registrations (" + currentRegistrations + ")");
        }

        event.setTitle(eventDto.getTitle());
        event.setDescription(eventDto.getDescription());
        event.setCategory(eventDto.getCategory());
        event.setStartDatetime(eventDto.getStartDatetime());
        event.setEndDatetime(eventDto.getEndDatetime());
        event.setLocation(eventDto.getLocation());
        event.setMaxCapacity(eventDto.getMaxCapacity());
        event.setRegistrationDeadline(eventDto.getRegistrationDeadline());
        event.setIsRecurring(eventDto.getIsRecurring() != null ? eventDto.getIsRecurring() : false);
        event.setRecurrencePattern(eventDto.getRecurrencePattern());
        event.setUpdatedDate(LocalDateTime.now());

        if (eventDto.getVenueId() != null) {
            venueRepository.findById(eventDto.getVenueId()).ifPresent(event::setVenue);
        }

        Event updatedEvent = eventRepository.save(event);
        return convertToDto(updatedEvent);
    }

    public EventDto getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return convertToDto(event);
    }

    public Page<EventDto> getAllEvents(Pageable pageable) {
        return eventRepository.findByStatus(EventStatus.APPROVED, pageable).map(this::convertToDto);
    }

    public Page<EventDto> getUpcomingEvents(Pageable pageable) {
        return eventRepository.findUpcomingEventsByStatus(EventStatus.APPROVED, LocalDateTime.now(), pageable)
                .map(this::convertToDto);
    }

    public Page<EventDto> searchEvents(String keyword, Pageable pageable) {
        return eventRepository.searchEventsByKeyword(keyword, pageable)
                .map(this::convertToDto);
    }

    public Page<EventDto> getEventsByOrganizer(Long organizerId, Pageable pageable) {
        return eventRepository.findEventsByOrganizer(organizerId, LocalDateTime.now(), pageable)
                .map(this::convertToDto);
    }

    public EventDto approveEvent(Long eventId, Long approverId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new RuntimeException("Approver not found"));

        event.setStatus(EventStatus.APPROVED);
        event.setApprovedBy(approver);
        event.setApprovalDate(LocalDateTime.now());

        Event approvedEvent = eventRepository.save(event);
        return convertToDto(approvedEvent);
    }

    public EventDto declineEvent(Long eventId, Long approverId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new RuntimeException("Approver not found"));

        event.setStatus(EventStatus.CANCELLED);
        event.setApprovedBy(approver);
        event.setApprovalDate(LocalDateTime.now());

        Event declinedEvent = eventRepository.save(event);
        return convertToDto(declinedEvent);
    }

    public EventDto submitEventForApproval(Long eventId, Long organizerId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new RuntimeException("Organizer not found"));

        if (!event.getOrganizer().getId().equals(organizerId)) {
            throw new RuntimeException("Only the event organizer can submit for approval");
        }

        if (event.getStatus() != EventStatus.DRAFT) {
            throw new RuntimeException("Only draft events can be submitted for approval");
        }

        // Auto-approve for admins and community managers
        if (organizer.getRole() == UserRole.ADMIN || organizer.getRole() == UserRole.COMMUNITY_MANAGER) {
            event.setStatus(EventStatus.APPROVED);
            event.setApprovedBy(organizer);
            event.setApprovalDate(LocalDateTime.now());
        } else {
            event.setStatus(EventStatus.PENDING_APPROVAL);
        }

        Event submittedEvent = eventRepository.save(event);
        return convertToDto(submittedEvent);
    }

    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }

    public EventDto registerForEvent(Long eventId, Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!event.getStatus().equals(EventStatus.APPROVED)) {
            throw new RuntimeException("Cannot register for event that is not approved");
        }

        if (registrationRepository.existsByEventIdAndUserId(eventId, userId)) {
            throw new RuntimeException("You are already registered for this event");
        }

        Integer currentCount = registrationRepository.countRegisteredByEventId(eventId);
        if (currentCount >= event.getMaxCapacity()) {
            throw new RuntimeException("Event is full - no more spots available");
        }

        EventRegistration registration = new EventRegistration(event, user);
        registrationRepository.save(registration);

        event.setCurrentRegistrations(currentCount + 1);
        Event updatedEvent = eventRepository.save(event);

        return convertToDto(updatedEvent);
    }

    private EventDto convertToDto(Event event) {
        EventDto dto = new EventDto();
        dto.setId(event.getId());
        dto.setTitle(event.getTitle());
        dto.setDescription(event.getDescription());
        dto.setCategory(event.getCategory());
        dto.setStartDatetime(event.getStartDatetime());
        dto.setEndDatetime(event.getEndDatetime());
        dto.setLocation(event.getLocation());
        dto.setMaxCapacity(event.getMaxCapacity());
        
        // Get actual registration count from database
        Integer actualCount = registrationRepository.countRegisteredByEventId(event.getId());
        dto.setCurrentRegistrations(actualCount != null ? actualCount : 0);
        
        dto.setRegistrationDeadline(event.getRegistrationDeadline());
        dto.setStatus(event.getStatus());
        dto.setIsRecurring(event.getIsRecurring());
        dto.setRecurrencePattern(event.getRecurrencePattern());
        dto.setCreatedDate(event.getCreatedDate());
        dto.setUpdatedDate(event.getUpdatedDate());

        if (event.getOrganizer() != null) {
            dto.setOrganizerId(event.getOrganizer().getId());
            dto.setOrganizerName(event.getOrganizer().getFirstName() + " " + event.getOrganizer().getLastName());
        }

        if (event.getVenue() != null) {
            dto.setVenueId(event.getVenue().getId());
            dto.setVenueName(event.getVenue().getVenueName());
        }

        return dto;
    }
}