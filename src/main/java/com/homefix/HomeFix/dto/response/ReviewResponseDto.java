package com.homefix.HomeFix.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ReviewResponseDto {
    private Long id;
    private Long bookingId;
    private String customerName;
    private String providerName;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
}