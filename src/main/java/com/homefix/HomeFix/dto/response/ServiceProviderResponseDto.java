package com.homefix.HomeFix.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceProviderResponseDto {
    private Long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String primarySkill;
    private int experienceYears;
    private boolean isAvailable;
    private boolean isVerified;
    private double rating;
}