package com.homefix.HomeFix.controller;

import com.homefix.HomeFix.dto.request.ReviewRequestDto;
import com.homefix.HomeFix.dto.response.ReviewResponseDto;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;
import com.homefix.HomeFix.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<ReviewResponseDto> createReview(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ReviewRequestDto requestDto) throws BadRequestException, ResourceNotFoundException {
        ReviewResponseDto response = reviewService.createReview(userDetails.getUsername(), requestDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<ReviewResponseDto>> getProviderReviews(@PathVariable Long providerId) throws ResourceNotFoundException {
        List<ReviewResponseDto> reviews = reviewService.getProviderReviews(providerId);
        return ResponseEntity.ok(reviews);
    }
}