package com.neighborhood.events.repository;

import com.neighborhood.events.model.EventRegistration;
import com.neighborhood.events.model.RegistrationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {
    
    Optional<EventRegistration> findByEventIdAndUserId(Long eventId, Long userId);
    
    @Query("SELECT er FROM EventRegistration er WHERE er.event.id = :eventId")
    Page<EventRegistration> findByEventId(@Param("eventId") Long eventId, Pageable pageable);
    
    @Query("SELECT er FROM EventRegistration er WHERE er.user.id = :userId ORDER BY er.registrationDate DESC")
    Page<EventRegistration> findByUserId(@Param("userId") Long userId, Pageable pageable);
    
    @Query("SELECT er FROM EventRegistration er WHERE er.event.id = :eventId AND er.status = :status")
    List<EventRegistration> findByEventIdAndStatus(@Param("eventId") Long eventId, @Param("status") RegistrationStatus status);
    
    @Query("SELECT COUNT(er) FROM EventRegistration er WHERE er.event.id = :eventId AND er.status = 'REGISTERED'")
    Integer countRegisteredByEventId(@Param("eventId") Long eventId);
    
    Boolean existsByEventIdAndUserId(Long eventId, Long userId);
}