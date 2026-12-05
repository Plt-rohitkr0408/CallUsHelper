package com.homefix.HomeFix.service;

import com.homefix.HomeFix.dto.response.ServiceProviderResponseDto;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;

import java.util.List;

public interface ServiceProviderService {
    ServiceProviderResponseDto registerAsProvider(String userEmail, String primarySkill, int experienceYears) throws BadRequestException, ResourceNotFoundException;
    ServiceProviderResponseDto toggleAvailability(String userEmail) throws ResourceNotFoundException;
    List<ServiceProviderResponseDto> getAvailableProvidersBySkill(String skill);
}