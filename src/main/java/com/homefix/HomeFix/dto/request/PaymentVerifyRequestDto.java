package com.homefix.HomeFix.dto.request;

import lombok.Data;

@Data
public class PaymentVerifyRequestDto {
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;
}