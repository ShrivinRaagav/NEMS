package com.neighborhood.events.controller;

import com.neighborhood.events.dto.EventDto;
import com.neighborhood.events.security.UserPrincipal;
import com.neighborhood.events.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Events", description = "Event management operations")
public class EventController {

    @Autowired
    private EventService eventService;

    @GetMapping
    @Operation(summary = "Get all events", description = "Retrieve paginated list of all events")
    public ResponseEntity<Page<EventDto>> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startDatetime") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        
        Sort.Direction direction = sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        Page<EventDto> events = eventService.getAllEvents(pageable);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/upcoming")
    public ResponseEntity<Page<EventDto>> getUpcomingEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("startDatetime"));
        Page<EventDto> events = eventService.getUpcomingEvents(pageable);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDto> getEventById(@PathVariable Long id) {
        EventDto event = eventService.getEventById(id);
        return ResponseEntity.ok(event);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<EventDto>> searchEvents(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("startDatetime"));
        Page<EventDto> events = eventService.searchEvents(keyword, pageable);
        return ResponseEntity.ok(events);
    }

    @PostMapping
    @PreAuthorize("hasRole('EVENT_ORGANIZER') or hasRole('COMMUNITY_MANAGER') or hasRole('ADMIN')")
    @Operation(summary = "Create event", description = "Create a new community event", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<EventDto> createEvent(
            @Valid @RequestBody EventDto eventDto,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        EventDto createdEvent = eventService.createEvent(eventDto, currentUser.getId());
        return ResponseEntity.ok(createdEvent);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('EVENT_ORGANIZER') or hasRole('COMMUNITY_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<EventDto> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventDto eventDto) {
        
        EventDto updatedEvent = eventService.updateEvent(id, eventDto);
        return ResponseEntity.ok(updatedEvent);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('COMMUNITY_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/register")
    public ResponseEntity<EventDto> registerForEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        EventDto event = eventService.registerForEvent(id, currentUser.getId());
        return ResponseEntity.ok(event);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ZONE_COORDINATOR') or hasRole('COMMUNITY_MANAGER') or hasRole('ADMIN')")
    @Operation(summary = "Approve event", description = "Approve a pending event", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<EventDto> approveEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        EventDto approvedEvent = eventService.approveEvent(id, currentUser.getId());
        return ResponseEntity.ok(approvedEvent);
    }

    @PostMapping("/{id}/decline")
    @PreAuthorize("hasRole('ZONE_COORDINATOR') or hasRole('COMMUNITY_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<EventDto> declineEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        EventDto declinedEvent = eventService.declineEvent(id, currentUser.getId());
        return ResponseEntity.ok(declinedEvent);
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('EVENT_ORGANIZER') or hasRole('COMMUNITY_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<EventDto> submitEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        EventDto submittedEvent = eventService.submitEventForApproval(id, currentUser.getId());
        return ResponseEntity.ok(submittedEvent);
    }

    @GetMapping("/my-events")
    public ResponseEntity<Page<EventDto>> getMyEvents(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("startDatetime"));
        Page<EventDto> events = eventService.getEventsByOrganizer(currentUser.getId(), pageable);
        return ResponseEntity.ok(events);
    }
}