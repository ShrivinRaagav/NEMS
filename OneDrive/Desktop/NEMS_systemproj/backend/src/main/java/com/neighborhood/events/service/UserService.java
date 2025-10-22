package com.neighborhood.events.service;

import com.neighborhood.events.dto.UserDto;
import com.neighborhood.events.model.User;
import com.neighborhood.events.model.UserRole;
import com.neighborhood.events.repository.UserRepository;
import com.neighborhood.events.repository.ZoneRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ZoneRepository zoneRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserDto createUser(UserDto userDto, String password) {
        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setEmail(userDto.getEmail());
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setAddress(userDto.getAddress());
        user.setPhoneNumber(userDto.getPhoneNumber());
        user.setRole(userDto.getRole() != null ? userDto.getRole() : UserRole.RESIDENT);
        user.setEmergencyContact(userDto.getEmergencyContact());
        
        if (userDto.getZoneId() != null) {
            zoneRepository.findById(userDto.getZoneId()).ifPresent(user::setZone);
        }

        User savedUser = userRepository.save(user);
        return convertToDto(savedUser);
    }

    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return convertToDto(user);
    }

    public UserDto updateUser(Long id, UserDto userDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setAddress(userDto.getAddress());
        user.setPhoneNumber(userDto.getPhoneNumber());
        user.setEmergencyContact(userDto.getEmergencyContact());
        
        if (userDto.getZoneId() != null) {
            zoneRepository.findById(userDto.getZoneId()).ifPresent(user::setZone);
        }

        User updatedUser = userRepository.save(user);
        return convertToDto(updatedUser);
    }

    public Page<UserDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::convertToDto);
    }

    public Page<UserDto> getUsersByZone(Long zoneId, Pageable pageable) {
        return userRepository.findByZoneId(zoneId, pageable).map(this::convertToDto);
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public UserDto assignUserToZone(Long userId, Long zoneId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (zoneId != null) {
            zoneRepository.findById(zoneId)
                    .ifPresentOrElse(
                            user::setZone,
                            () -> { throw new RuntimeException("Zone not found"); }
                    );
        } else {
            user.setZone(null);
        }

        User updatedUser = userRepository.save(user);
        return convertToDto(updatedUser);
    }

    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setAddress(user.getAddress());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setRole(user.getRole());
        dto.setEmergencyContact(user.getEmergencyContact());
        dto.setIsActive(user.getIsActive());
        dto.setEmailVerified(user.getEmailVerified());
        
        if (user.getZone() != null) {
            dto.setZoneId(user.getZone().getId());
            dto.setZoneName(user.getZone().getZoneName());
        }
        
        return dto;
    }
}