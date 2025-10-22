package com.neighborhood.events.service;

import com.neighborhood.events.dto.ZoneDto;
import com.neighborhood.events.model.Zone;
import com.neighborhood.events.model.User;
import com.neighborhood.events.repository.ZoneRepository;
import com.neighborhood.events.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ZoneService {

    @Autowired
    private ZoneRepository zoneRepository;

    @Autowired
    private UserRepository userRepository;

    public List<ZoneDto> getAllZones() {
        return zoneRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public ZoneDto createZone(ZoneDto zoneDto) {
        Zone zone = new Zone();
        zone.setZoneName(zoneDto.getZoneName());
        zone.setDescription(zoneDto.getDescription());
        zone.setBoundaries(zoneDto.getBoundaries());
        zone.setPopulation(zoneDto.getPopulation());

        Zone savedZone = zoneRepository.save(zone);
        return convertToDto(savedZone);
    }

    public ZoneDto assignCoordinator(Long zoneId, Long coordinatorId) {
        Zone zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new RuntimeException("Zone not found"));
        
        User coordinator = userRepository.findById(coordinatorId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        zone.setCoordinator(coordinator);
        Zone updatedZone = zoneRepository.save(zone);
        return convertToDto(updatedZone);
    }

    private ZoneDto convertToDto(Zone zone) {
        ZoneDto dto = new ZoneDto();
        dto.setId(zone.getId());
        dto.setZoneName(zone.getZoneName());
        dto.setDescription(zone.getDescription());
        dto.setBoundaries(zone.getBoundaries());
        dto.setPopulation(zone.getPopulation());

        if (zone.getCoordinator() != null) {
            dto.setCoordinatorId(zone.getCoordinator().getId());
            dto.setCoordinatorName(zone.getCoordinator().getFirstName() + " " + zone.getCoordinator().getLastName());
        }

        return dto;
    }
}