package com.tradingplatform.service;

import com.tradingplatform.model.dto.request.RegisterRequest;
import com.tradingplatform.model.dto.request.LoginRequest;
import com.tradingplatform.model.dto.response.AuthResponse;
import com.tradingplatform.model.dto.response.UserResponseDTO;
import com.tradingplatform.model.entity.User;
import com.tradingplatform.model.enums.UserRole;
import com.tradingplatform.repository.UserRepository;
import com.tradingplatform.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsernameOrEmail(request.getUsername(), request.getEmail())) {
            throw new RuntimeException("Username or email already exists");
        }
        
        User user = User.builder()
            .username(request.getUsername())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .role(UserRole.USER)
            .isActive(true)
            .emailVerified(false)
            .accountBalance(new BigDecimal("100000.00"))
            .initialBalance(new BigDecimal("100000.00"))
            .totalDeposits(new BigDecimal("100000.00"))
            .totalWithdrawals(BigDecimal.ZERO)
            .createdAt(LocalDateTime.now())
            .build();
        
        user = userRepository.save(user);
        
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), user.getRole().toString());
        
        return AuthResponse.builder()
            .token(token)
            .tokenType("Bearer")
            .expiresIn(604800000L)
            .user(mapToUserDTO(user))
            .build();
    }
    
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), request.getPassword())
        );
        
        User user = userRepository.findByUsernameOrEmail(request.getUsernameOrEmail(), request.getUsernameOrEmail())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
        
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), user.getRole().toString());
        
        return AuthResponse.builder()
            .token(token)
            .tokenType("Bearer")
            .expiresIn(604800000L)
            .user(mapToUserDTO(user))
            .build();
    }
    
    private UserResponseDTO mapToUserDTO(User user) {
        return UserResponseDTO.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .role(user.getRole())
            .isActive(user.getIsActive())
            .emailVerified(user.getEmailVerified())
            .phoneNumber(user.getPhoneNumber())
            .profilePictureUrl(user.getProfilePictureUrl())
            .accountBalance(user.getAccountBalance())
            .initialBalance(user.getInitialBalance())
            .createdAt(user.getCreatedAt())
            .lastLogin(user.getLastLogin())
            .build();
    }
}
