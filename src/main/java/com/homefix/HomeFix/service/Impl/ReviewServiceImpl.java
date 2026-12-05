package com.homefix.HomeFix.service.Impl;

import com.homefix.HomeFix.dto.request.ReviewRequestDto;
import com.homefix.HomeFix.dto.response.ReviewResponseDto;
import com.homefix.HomeFix.enums.BookingStatus;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;
import com.homefix.HomeFix.model.Booking;
import com.homefix.HomeFix.model.Review;
import com.homefix.HomeFix.model.ServiceProvider;
import com.homefix.HomeFix.model.User;
import com.homefix.HomeFix.repository.BookingRepository;
import com.homefix.HomeFix.repository.ReviewRepository;
import com.homefix.HomeFix.repository.ServiceProviderRepository;
import com.homefix.HomeFix.repository.UserRepository;
import com.homefix.HomeFix.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ServiceProviderRepository serviceProviderRepository;

    @Override
    @Transactional
    public ReviewResponseDto createReview(String userEmail, ReviewRequestDto requestDto) throws ResourceNotFoundException, BadRequestException {
        User user = userRepository.findByEmail(userEmail);
        if(user == null){
            throw new ResourceNotFoundException("User not found with email: " + userEmail);
        }
        Booking booking = bookingRepository.findById(requestDto.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + requestDto.getBookingId()));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You are not authorized to review this booking.");
        }

        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BadRequestException("Reviews can only be left for completed bookings.");
        }

        if (reviewRepository.findByBookingId(booking.getId()).isPresent()) {
            throw new BadRequestException("A review has already been submitted for this booking.");
        }

        ServiceProvider provider = booking.getServiceProvider();
        if (provider == null) {
            throw new BadRequestException("No service provider was assigned to this booking.");
        }

        Review review = Review.builder()
                .booking(booking)
                .user(user)
                .serviceProvider(provider)
                .rating(requestDto.getRating())
                .comment(requestDto.getComment())
                .createdAt(LocalDateTime.now())
                .build();

        Review savedReview = reviewRepository.save(review);

        // Automatically recalculate and update the provider's average rating
        Double avgRating = reviewRepository.calculateAverageRatingByProviderId(provider.getId());
        if (avgRating != null) {
            provider.setRating(Math.round(avgRating * 10.0) / 10.0); // rounded to 1 decimal place
            serviceProviderRepository.save(provider);
        }

        return mapToDto(savedReview);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponseDto> getProviderReviews(Long providerId) throws ResourceNotFoundException {
        ServiceProvider provider = serviceProviderRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Service provider not found with id: " + providerId));

        return reviewRepository.findByServiceProvider(provider).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private ReviewResponseDto mapToDto(Review review) {
        return ReviewResponseDto.builder()
                .id(review.getId())
                .bookingId(review.getBooking().getId())
                .customerName(review.getUser().getFullName())
                .providerName(review.getServiceProvider().getUser().getFullName())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }
}