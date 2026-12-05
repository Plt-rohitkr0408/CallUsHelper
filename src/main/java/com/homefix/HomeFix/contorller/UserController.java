package com.homefix.HomeFix.contorller;

import com.homefix.HomeFix.dto.request.*;
import com.homefix.HomeFix.dto.response.*;
import com.homefix.HomeFix.dto.request.UserRegistrationDto;
import com.homefix.HomeFix.dto.response.AuthResponseDto;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;
import com.homefix.HomeFix.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> registerUser(@Valid @RequestBody UserRegistrationDto registrationDto) throws BadRequestException {
        AuthResponseDto response = userService.registerUser(registrationDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> loginUser(@Valid @RequestBody LoginRequestDto loginRequestDto) throws ResourceNotFoundException {
        AuthResponseDto response = userService.loginUser(loginRequestDto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponseDto> getCurrentUserProfile(@AuthenticationPrincipal UserDetails userDetails) {
        UserProfileResponseDto profile = userService.getCurrentUserProfile(userDetails.getUsername());
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfileResponseDto> updateUserProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UpdateProfileRequestDto updateDto) throws BadRequestException {
        UserProfileResponseDto updatedProfile = userService.updateUserProfile(userDetails.getUsername(), updateDto);
        return ResponseEntity.ok(updatedProfile);
    }

    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequestDto changePasswordDto) throws BadRequestException {
        userService.changePassword(userDetails.getUsername(), changePasswordDto);
        return ResponseEntity.ok("Password changed successfully.");
    }

    @PostMapping("/me/addresses")
    public ResponseEntity<AddressResponseDto> addAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AddressRequestDto addressDto) {
        AddressResponseDto address = userService.addAddress(userDetails.getUsername(), addressDto);
        return new ResponseEntity<>(address, HttpStatus.CREATED);
    }

    @GetMapping("/me/addresses")
    public ResponseEntity<List<AddressResponseDto>> getUserAddresses(@AuthenticationPrincipal UserDetails userDetails) {
        List<AddressResponseDto> addresses = userService.getUserAddresses(userDetails.getUsername());
        return ResponseEntity.ok(addresses);
    }

    @DeleteMapping("/me/addresses/{addressId}")
    public ResponseEntity<String> deleteAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long addressId) throws ResourceNotFoundException {
        userService.deleteAddress(userDetails.getUsername(), addressId);
        return ResponseEntity.ok("Address deleted successfully.");
    }
}
