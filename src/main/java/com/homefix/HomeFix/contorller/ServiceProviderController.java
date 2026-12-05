package com.homefix.HomeFix.contorller;

import com.homefix.HomeFix.dto.response.ServiceProviderResponseDto;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;
import com.homefix.HomeFix.service.ServiceProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/providers")
@RequiredArgsConstructor
public class ServiceProviderController {

    private final ServiceProviderService providerService;

    @PostMapping("/register")
    public ResponseEntity<ServiceProviderResponseDto> registerAsProvider(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String primarySkill,
            @RequestParam int experienceYears) throws BadRequestException, ResourceNotFoundException {
        ServiceProviderResponseDto response = providerService.registerAsProvider(userDetails.getUsername(), primarySkill, experienceYears);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PatchMapping("/availability")
    public ResponseEntity<ServiceProviderResponseDto> toggleAvailability(
            @AuthenticationPrincipal UserDetails userDetails) throws ResourceNotFoundException {
        ServiceProviderResponseDto response = providerService.toggleAvailability(userDetails.getUsername());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ServiceProviderResponseDto>> getAvailableProvidersBySkill(
            @RequestParam String skill) {
        List<ServiceProviderResponseDto> providers = providerService.getAvailableProvidersBySkill(skill);
        return ResponseEntity.ok(providers);
    }
}