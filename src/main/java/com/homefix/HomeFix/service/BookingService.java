package com.homefix.HomeFix.service;

import com.homefix.HomeFix.dto.request.BookingRequestDto;
import com.homefix.HomeFix.dto.response.BookingResponseDto;
import com.homefix.HomeFix.enums.BookingStatus;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;

import java.util.List;

public interface BookingService {
    BookingResponseDto createBooking(String userEmail, BookingRequestDto requestDto) throws ResourceNotFoundException;
    List<BookingResponseDto> getUserBookings(String userEmail) throws ResourceNotFoundException;
    BookingResponseDto cancelBooking(String userEmail, Long bookingId) throws BadRequestException, ResourceNotFoundException;
    BookingResponseDto updateBookingStatus(Long bookingId, String newStatus) throws ResourceNotFoundException;
    BookingResponseDto assignProviderToBooking(Long bookingId, Long providerId) throws ResourceNotFoundException, BadRequestException;
    BookingResponseDto autoAssignProvider(Long bookingId) throws BadRequestException, ResourceNotFoundException;
}