package com.homefix.HomeFix.service.Impl;


import com.homefix.HomeFix.SecurityConfig.JwtService;
import com.homefix.HomeFix.dto.request.*;
import com.homefix.HomeFix.dto.response.AddressResponseDto;
import com.homefix.HomeFix.dto.response.AuthResponseDto;
import com.homefix.HomeFix.dto.response.UserProfileResponseDto;
import com.homefix.HomeFix.enums.Role;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;
import com.homefix.HomeFix.model.Address;
import com.homefix.HomeFix.model.User;
import com.homefix.HomeFix.repository.AddressRepository;
import com.homefix.HomeFix.repository.UserRepository;
import com.homefix.HomeFix.service.UserService;
import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService tokenProvider;

    @Override
    @Transactional
    public AuthResponseDto registerUser(UserRegistrationDto registrationDto) throws BadRequestException {

        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new BadRequestException("Email is already registered!");
        }

        if (userRepository.existsByPhoneNumber(registrationDto.getPhoneNumber())) {
            throw new BadRequestException("Phone number is already registered!");
        }

        Role userRole = Role.ROLE_CUSTOMER;
        if (registrationDto.getRole() != null) {
            try {
                userRole = Role.valueOf(registrationDto.getRole().toUpperCase());
            } catch (IllegalArgumentException e) {
                userRole = Role.ROLE_CUSTOMER;
            }
        }

        User user = User.builder()
                .fullName(registrationDto.getFullName())
                .email(registrationDto.getEmail().toLowerCase().trim())
                .password(passwordEncoder.encode(registrationDto.getPassword()))
                .phoneNumber(registrationDto.getPhoneNumber())
                .role(userRole)
                .emailVerified(false)
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        registrationDto.getEmail(),
                        registrationDto.getPassword()
                )
        );

        String token = tokenProvider.accessToken(authentication.getName());

        return AuthResponseDto.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .role(savedUser.getRole().name())
                .build();
    }

    @Override
    public AuthResponseDto loginUser(LoginRequestDto loginRequestDto) throws ResourceNotFoundException {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.getEmail().toLowerCase().trim(),
                        loginRequestDto.getPassword()
                )
        );

        User user = userRepository.findByEmail(loginRequestDto.getEmail());

        if(user == null){
            throw  new ResourceNotFoundException("User not found with email: " + loginRequestDto.getEmail());
        }
        String token = tokenProvider.accessToken(authentication.getName());

        return AuthResponseDto.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponseDto getCurrentUserProfile(String userEmail) {
        User user = getUserByEmail(userEmail);
        return mapToProfileDto(user);
    }

    @Override
    @Transactional
    public UserProfileResponseDto updateUserProfile(String userEmail, UpdateProfileRequestDto updateDto) throws BadRequestException {
        User user = getUserByEmail(userEmail);

        if (updateDto.getFullName() != null && !updateDto.getFullName().isBlank()) {
            user.setFullName(updateDto.getFullName());
        }
        if (updateDto.getPhoneNumber() != null && !updateDto.getPhoneNumber().isBlank()) {
            if (!user.getPhoneNumber().equals(updateDto.getPhoneNumber())
                    && userRepository.existsByPhoneNumber(updateDto.getPhoneNumber())) {
                throw new BadRequestException("Phone number already in use by another account.");
            }
            user.setPhoneNumber(updateDto.getPhoneNumber());
        }
        if (updateDto.getProfileImageUrl() != null) {
            user.setProfileImageUrl(updateDto.getProfileImageUrl());
        }

        User updatedUser = userRepository.save(user);
        return mapToProfileDto(updatedUser);
    }

    @Override
    @Transactional
    public void changePassword(String userEmail, ChangePasswordRequestDto changePasswordDto) throws BadRequestException {
        User user = getUserByEmail(userEmail);

        if (!passwordEncoder.matches(changePasswordDto.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password does not match!");
        }

        user.setPassword(passwordEncoder.encode(changePasswordDto.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public AddressResponseDto addAddress(String userEmail, AddressRequestDto addressDto) {
        User user = getUserByEmail(userEmail);

        if (addressDto.isDefault()) {
            addressRepository.findByUserAndIsDefaultTrue(user)
                    .ifPresent(addr -> {
                        addr.setDefault(false);
                        addressRepository.save(addr);
                    });
        }

        Address address = Address.builder()
                .streetAddress(addressDto.getStreetAddress())
                .landmark(addressDto.getLandmark())
                .city(addressDto.getCity())
                .state(addressDto.getState())
                .postalCode(addressDto.getPostalCode())
                .addressType(addressDto.getAddressType() != null ? addressDto.getAddressType() : "HOME")
                .isDefault(addressDto.isDefault())
                .user(user)
                .build();

        Address savedAddress = addressRepository.save(address);
        return mapToAddressDto(savedAddress);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponseDto> getUserAddresses(String userEmail) {
        User user = getUserByEmail(userEmail);
        return addressRepository.findByUser(user)
                .stream()
                .map(this::mapToAddressDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteAddress(String userEmail, Long addressId) throws ResourceNotFoundException {
        User user = getUserByEmail(userEmail);
        Address address = addressRepository.findByIdAndUser(addressId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found for this user with id: " + addressId));

        addressRepository.delete(address);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    private UserProfileResponseDto mapToProfileDto(User user) {
        return UserProfileResponseDto.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole().name())
                .profileImageUrl(user.getProfileImageUrl())
                .emailVerified(user.isEmailVerified())
                .createdAt(user.getCreatedAt())
                .build();
    }

    private AddressResponseDto mapToAddressDto(Address address) {
        return AddressResponseDto.builder()
                .id(address.getId())
                .streetAddress(address.getStreetAddress())
                .landmark(address.getLandmark())
                .city(address.getCity())
                .state(address.getState())
                .postalCode(address.getPostalCode())
                .addressType(address.getAddressType())
                .isDefault(address.isDefault())
                .build();
    }
}
