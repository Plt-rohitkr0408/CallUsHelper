package com.homefix.HomeFix.service.Impl;

import com.homefix.HomeFix.dto.response.ServiceProviderResponseDto;
import com.homefix.HomeFix.enums.Role;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;
import com.homefix.HomeFix.model.ServiceProvider;
import com.homefix.HomeFix.model.User;
import com.homefix.HomeFix.repository.ServiceProviderRepository;
import com.homefix.HomeFix.repository.UserRepository;
import com.homefix.HomeFix.service.ServiceProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceProviderServiceImpl implements ServiceProviderService {

    private final ServiceProviderRepository providerRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ServiceProviderResponseDto registerAsProvider(String userEmail, String primarySkill, int experienceYears) throws BadRequestException, ResourceNotFoundException {
        User user = userRepository.findByEmail(userEmail);

        if(user == null){
           throw  new ResourceNotFoundException("User not found with email: " + userEmail);
        }
        if (providerRepository.findByUser(user).isPresent()) {
            throw new BadRequestException("User is already registered as a service provider.");
        }

        user.setRole(Role.ROLE_PROVIDER);
        userRepository.save(user);

        ServiceProvider provider = ServiceProvider.builder()
                .user(user)
                .primarySkill(primarySkill.toUpperCase())
                .experienceYears(experienceYears)
                .isAvailable(true)
                .isVerified(false) // Requires admin verification
                .rating(0.0)
                .build();

        ServiceProvider savedProvider = providerRepository.save(provider);
        return mapToDto(savedProvider);
    }

    @Override
    @Transactional
    public ServiceProviderResponseDto toggleAvailability(String userEmail) throws ResourceNotFoundException {
        User user = userRepository.findByEmail(userEmail);

        if(user == null){
            throw new ResourceNotFoundException("User not found with email: " + userEmail);
        }

        ServiceProvider provider = providerRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Service provider profile not found"));

        provider.setAvailable(!provider.isAvailable());
        ServiceProvider updated = providerRepository.save(provider);
        return mapToDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceProviderResponseDto> getAvailableProvidersBySkill(String skill) {
        return providerRepository.findByPrimarySkillAndIsAvailableTrue(skill.toUpperCase())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private ServiceProviderResponseDto mapToDto(ServiceProvider provider) {
        return ServiceProviderResponseDto.builder()
                .id(provider.getId())
                .fullName(provider.getUser().getFullName())
                .email(provider.getUser().getEmail())
                .phoneNumber(provider.getUser().getPhoneNumber())
                .primarySkill(provider.getPrimarySkill())
                .experienceYears(provider.getExperienceYears())
                .isAvailable(provider.isAvailable())
                .isVerified(provider.isVerified())
                .rating(provider.getRating())
                .build();
    }
}