package com.neighborhood.events.repository;

import com.neighborhood.events.model.Event;
import com.neighborhood.events.model.EventCategory;
import com.neighborhood.events.model.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    
    @Query("SELECT e FROM Event e WHERE e.status = :status AND e.startDatetime >= :fromDate ORDER BY e.startDatetime")
    Page<Event> findUpcomingEventsByStatus(@Param("status") EventStatus status, @Param("fromDate") LocalDateTime fromDate, Pageable pageable);
    
    @Query("SELECT e FROM Event e JOIN e.venue v WHERE v.zone.id = :zoneId AND e.startDatetime BETWEEN :startDate AND :endDate")
    List<Event> findEventsByZoneAndDateRange(@Param("zoneId") Long zoneId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT e FROM Event e WHERE e.status = 'APPROVED' AND (LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(e.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Event> searchEventsByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT COUNT(er) FROM EventRegistration er WHERE er.event.id = :eventId AND er.status = 'REGISTERED'")
    Integer getRegisteredCount(@Param("eventId") Long eventId);
    
    @Query("SELECT e FROM Event e WHERE e.organizer.id = :organizerId AND e.startDatetime >= :fromDate ORDER BY e.startDatetime")
    Page<Event> findEventsByOrganizer(@Param("organizerId") Long organizerId, @Param("fromDate") LocalDateTime fromDate, Pageable pageable);
    
    Page<Event> findByCategory(EventCategory category, Pageable pageable);
    Page<Event> findByStatus(EventStatus status, Pageable pageable);
    
    @Query("SELECT e FROM Event e WHERE e.venue.zone.id = :zoneId")
    Page<Event> findByVenueZoneId(@Param("zoneId") Long zoneId, Pageable pageable);
}