package com.homefix.HomeFix.contorller;

import com.homefix.HomeFix.dto.request.BookingRequestDto;
import com.homefix.HomeFix.dto.response.BookingResponseDto;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;
import com.homefix.HomeFix.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponseDto> createBooking(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody BookingRequestDto requestDto) throws ResourceNotFoundException {
        BookingResponseDto response = bookingService.createBooking(userDetails.getUsername(), requestDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<BookingResponseDto>> getUserBookings(
            @AuthenticationPrincipal UserDetails userDetails) throws ResourceNotFoundException {
        List<BookingResponseDto> bookings = bookingService.getUserBookings(userDetails.getUsername());
        return ResponseEntity.ok(bookings);
    }

    @PatchMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingResponseDto> cancelBooking(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long bookingId) throws BadRequestException, ResourceNotFoundException {
        BookingResponseDto response = bookingService.cancelBooking(userDetails.getUsername(), bookingId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{bookingId}/assign/{providerId}")
    public ResponseEntity<BookingResponseDto> assignProvider(
            @PathVariable Long bookingId,
            @PathVariable Long providerId) throws BadRequestException, ResourceNotFoundException {
        BookingResponseDto response = bookingService.assignProviderToBooking(bookingId, providerId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{bookingId}/auto-assign")
    public ResponseEntity<BookingResponseDto> autoAssignBooking(
            @PathVariable Long bookingId) throws BadRequestException, ResourceNotFoundException {
        BookingResponseDto response = bookingService.autoAssignProvider(bookingId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{bookingId}/status")
    public ResponseEntity<BookingResponseDto> updateBookingStatus(
            @PathVariable Long bookingId,
            @RequestParam String status) throws ResourceNotFoundException {
        BookingResponseDto response = bookingService.updateBookingStatus(bookingId, status);
        return ResponseEntity.ok(response);
    }

}