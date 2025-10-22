package com.neighborhood.events.repository;

import com.neighborhood.events.model.Venue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {
    
    @Query("SELECT v FROM Venue v WHERE v.zone.id = :zoneId")
    Page<Venue> findByZoneId(@Param("zoneId") Long zoneId, Pageable pageable);
    
    @Query("SELECT v FROM Venue v WHERE v.isAvailable = true")
    Page<Venue> findAvailableVenues(Pageable pageable);
    
    @Query("SELECT v FROM Venue v WHERE LOWER(v.venueName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Venue> searchByName(@Param("keyword") String keyword, Pageable pageable);
}