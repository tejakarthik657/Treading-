package com.tradingplatform.controller;

import com.tradingplatform.model.entity.User;
import com.tradingplatform.model.entity.UserPreferences;
import com.tradingplatform.model.dto.response.UserResponseDTO;
import com.tradingplatform.model.dto.response.ApiResponse;
import com.tradingplatform.repository.UserRepository;
import com.tradingplatform.repository.UserPreferencesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserRepository userRepository;
    private final UserPreferencesRepository preferencesRepository;
    
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponseDTO>> getUser(@PathVariable Long userId) {
        return userRepository.findById(userId)
            .map(user -> {
                UserResponseDTO dto = UserResponseDTO.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .role(user.getRole())
                    .balance(user.getBalance())
                    .createdAt(user.getCreatedAt())
                    .lastLogin(user.getLastLogin())
                    .build();
                return ResponseEntity.ok(ApiResponse.success(dto, "User retrieved"));
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @GetMapping("/{userId}/preferences")
    public ResponseEntity<ApiResponse<UserPreferences>> getPreferences(@PathVariable Long userId) {
        return preferencesRepository.findByUserId(userId)
            .map(prefs -> ResponseEntity.ok(ApiResponse.success(prefs, "Preferences retrieved")))
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{userId}/preferences")
    public ResponseEntity<ApiResponse<UserPreferences>> updatePreferences(
            @PathVariable Long userId,
            @RequestBody UserPreferences preferences) {
        UserPreferences updated = preferencesRepository.save(preferences);
        return ResponseEntity.ok(ApiResponse.success(updated, "Preferences updated"));
    }
}
