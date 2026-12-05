package com.homefix.HomeFix.service;

import com.homefix.HomeFix.dto.request.*;
import com.homefix.HomeFix.dto.response.AddressResponseDto;
import com.homefix.HomeFix.dto.response.AuthResponseDto;
import com.homefix.HomeFix.dto.response.UserProfileResponseDto;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;

import java.util.List;

public interface UserService {

    AuthResponseDto registerUser(UserRegistrationDto registrationDto) throws BadRequestException;

    AuthResponseDto loginUser(LoginRequestDto loginRequestDto) throws ResourceNotFoundException;

    UserProfileResponseDto getCurrentUserProfile(String userEmail);

    UserProfileResponseDto updateUserProfile(String userEmail, UpdateProfileRequestDto updateDto) throws BadRequestException;

    void changePassword(String userEmail, ChangePasswordRequestDto changePasswordDto) throws BadRequestException;

    AddressResponseDto addAddress(String userEmail, AddressRequestDto addressDto);

    List<AddressResponseDto> getUserAddresses(String userEmail);

    void deleteAddress(String userEmail, Long addressId) throws ResourceNotFoundException;
}
