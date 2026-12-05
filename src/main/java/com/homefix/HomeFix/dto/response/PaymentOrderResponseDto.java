package com.homefix.HomeFix.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class PaymentOrderResponseDto {
    private String razorpayOrderId;
    private BigDecimal amount;
    private String currency;
    private String keyId;
}