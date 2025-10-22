package com.neighborhood.events.controller;

import com.neighborhood.events.dto.UserDto;
import com.neighborhood.events.security.UserPrincipal;
import com.neighborhood.events.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
@Tag(name = "Users", description = "User management operations")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Get current authenticated user profile", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<UserDto> getCurrentUser(@AuthenticationPrincipal UserPrincipal currentUser) {
        UserDto user = userService.getUserById(currentUser.getId());
        return ResponseEntity.ok(user);
    }

    @PutMapping("/me")
    public ResponseEntity<UserDto> updateCurrentUser(
            @Valid @RequestBody UserDto userDto,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        UserDto updatedUser = userService.updateUser(currentUser.getId(), userDto);
        return ResponseEntity.ok(updatedUser);
    }

    @GetMapping
    @PreAuthorize("hasRole('ZONE_COORDINATOR') or hasRole('COMMUNITY_MANAGER') or hasRole('ADMIN')")
    @Operation(summary = "Get all users", description = "Get paginated list of all users", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Page<UserDto>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<UserDto> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('COMMUNITY_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        UserDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/zone/{zoneId}")
    @PreAuthorize("hasRole('ZONE_COORDINATOR') or hasRole('COMMUNITY_MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<Page<UserDto>> getUsersByZone(
            @PathVariable Long zoneId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<UserDto> users = userService.getUsersByZone(zoneId, pageable);
        return ResponseEntity.ok(users);
    }

    @PutMapping("/{id}/zone")
    @PreAuthorize("hasRole('ADMIN') or hasRole('COMMUNITY_MANAGER')")
    public ResponseEntity<UserDto> assignUserToZone(
            @PathVariable Long id,
            @RequestParam Long zoneId) {
        
        UserDto updatedUser = userService.assignUserToZone(id, zoneId);
        return ResponseEntity.ok(updatedUser);
    }
}