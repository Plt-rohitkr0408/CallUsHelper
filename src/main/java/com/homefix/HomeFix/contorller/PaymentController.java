package com.homefix.HomeFix.controller;

import com.homefix.HomeFix.dto.request.PaymentVerifyRequestDto;
import com.homefix.HomeFix.dto.response.PaymentOrderResponseDto;
import com.homefix.HomeFix.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-order/{bookingId}")
    public ResponseEntity<PaymentOrderResponseDto> createOrder(@PathVariable Long bookingId) {
        try {
            PaymentOrderResponseDto response = paymentService.createRazorpayOrder(bookingId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(@RequestBody PaymentVerifyRequestDto verifyRequest) {
        boolean isValid = paymentService.verifyPaymentSignature(verifyRequest);
        if (isValid) {
            return ResponseEntity.ok("Payment verified successfully and booking confirmed!");
        } else {
            return ResponseEntity.badRequest().body("Invalid payment signature.");
        }
    }
}