package com.neighborhood.events.controller;

import com.neighborhood.events.dto.ZoneDto;
import com.neighborhood.events.service.ZoneService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/zones")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Zones", description = "Zone management operations")
public class ZoneController {

    @Autowired
    private ZoneService zoneService;

    @GetMapping
    @PreAuthorize("hasRole('ZONE_COORDINATOR') or hasRole('COMMUNITY_MANAGER') or hasRole('ADMIN')")
    @Operation(summary = "Get all zones", description = "Get list of all neighborhood zones", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<ZoneDto>> getAllZones() {
        List<ZoneDto> zones = zoneService.getAllZones();
        return ResponseEntity.ok(zones);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ZoneDto> createZone(@RequestBody ZoneDto zoneDto) {
        ZoneDto createdZone = zoneService.createZone(zoneDto);
        return ResponseEntity.ok(createdZone);
    }

    @PutMapping("/{id}/coordinator")
    @PreAuthorize("hasRole('ADMIN') or hasRole('COMMUNITY_MANAGER')")
    public ResponseEntity<ZoneDto> assignCoordinator(
            @PathVariable Long id,
            @RequestParam Long coordinatorId) {
        
        ZoneDto updatedZone = zoneService.assignCoordinator(id, coordinatorId);
        return ResponseEntity.ok(updatedZone);
    }
}