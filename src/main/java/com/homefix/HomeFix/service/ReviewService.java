package com.homefix.HomeFix.service;

import com.homefix.HomeFix.dto.request.ReviewRequestDto;
import com.homefix.HomeFix.dto.response.ReviewResponseDto;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;

import java.util.List;

public interface ReviewService {
    ReviewResponseDto createReview(String userEmail, ReviewRequestDto requestDto) throws ResourceNotFoundException, BadRequestException;
    List<ReviewResponseDto> getProviderReviews(Long providerId) throws ResourceNotFoundException;
}