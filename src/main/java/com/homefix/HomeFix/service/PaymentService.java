package com.homefix.HomeFix.service;

import com.homefix.HomeFix.dto.response.PaymentOrderResponseDto;
import com.homefix.HomeFix.dto.request.PaymentVerifyRequestDto;

public interface PaymentService {
    PaymentOrderResponseDto createRazorpayOrder(Long bookingId) throws Exception;
    boolean verifyPaymentSignature(PaymentVerifyRequestDto verifyRequest);
}