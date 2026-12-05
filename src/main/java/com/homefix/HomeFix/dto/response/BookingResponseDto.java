package com.homefix.HomeFix.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponseDto {
    private Long id;
    private String serviceName;
    private BigDecimal price;
    private LocalDateTime scheduledTime;
    private String status;
    private String streetAddress;
    private String city;
    private String notes;
    private LocalDateTime createdAt;
    private Long providerId;
    private String providerName;
    private String providerPhoneNumber;
}