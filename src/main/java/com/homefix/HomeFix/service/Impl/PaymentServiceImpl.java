package com.homefix.HomeFix.service.Impl;

import com.homefix.HomeFix.dto.request.PaymentVerifyRequestDto;
import com.homefix.HomeFix.dto.response.PaymentOrderResponseDto;
import com.homefix.HomeFix.enums.PaymentStatus;
import com.homefix.HomeFix.exception.ResourceNotFoundException;
import com.homefix.HomeFix.model.Booking;
import com.homefix.HomeFix.repository.BookingRepository;
import com.homefix.HomeFix.service.PaymentService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final BookingRepository bookingRepository;

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    private RazorpayClient razorpayClient;

    @PostConstruct
    public void init() throws Exception {
        this.razorpayClient = new RazorpayClient(keyId, keySecret);
    }

    @Override
    @Transactional
    public PaymentOrderResponseDto createRazorpayOrder(Long bookingId) throws Exception {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        // Razorpay accepts amounts in paise (Multiply INR by 100)
        long amountInPaise = booking.getPrice().multiply(new java.math.BigDecimal(100)).longValue();

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "booking_rcpt_" + booking.getId());

        Order razorpayOrder = razorpayClient.orders.create(orderRequest);
        String razorpayOrderId = razorpayOrder.get("id");

        booking.setRazorpayOrderId(razorpayOrderId);
        bookingRepository.save(booking);

        return PaymentOrderResponseDto.builder()
                .razorpayOrderId(razorpayOrderId)
                .amount(booking.getPrice())
                .currency("INR")
                .keyId(keyId)
                .build();
    }

    @Override
    @Transactional
    public boolean verifyPaymentSignature(PaymentVerifyRequestDto requestDto) {
        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", requestDto.getRazorpayOrderId());
            options.put("razorpay_payment_id", requestDto.getRazorpayPaymentId());
            options.put("razorpay_signature", requestDto.getRazorpaySignature());

            // Verify signature using Razorpay utility
            boolean isSignatureValid = Utils.verifyPaymentSignature(options, keySecret);

            if (isSignatureValid) {
                Booking booking = bookingRepository.findByRazorpayOrderId(requestDto.getRazorpayOrderId())
                        .orElseThrow(() -> new ResourceNotFoundException("Booking not found for order id"));

                booking.setRazorpayPaymentId(requestDto.getRazorpayPaymentId());
                booking.setPaymentStatus(PaymentStatus.PAID);
                bookingRepository.save(booking);
                return true;
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }
}