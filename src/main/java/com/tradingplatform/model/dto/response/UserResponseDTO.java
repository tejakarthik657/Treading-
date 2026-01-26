package com.tradingplatform.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.tradingplatform.model.enums.UserRole;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {
    
    private Long id;
    
    private String username;
    
    private String email;
    
    private String firstName;
    
    private String lastName;
    
    private UserRole role;
    
    private Boolean isActive;
    
    private Boolean emailVerified;
    
    private String phoneNumber;
    
    private String profilePictureUrl;
    
    private BigDecimal accountBalance;
    
    private BigDecimal initialBalance;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime lastLogin;
}
