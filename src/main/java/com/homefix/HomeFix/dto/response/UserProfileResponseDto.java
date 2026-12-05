package com.homefix.HomeFix.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponseDto {

    private Long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String role;
    private String profileImageUrl;
    private boolean emailVerified;
    private LocalDateTime createdAt;
}