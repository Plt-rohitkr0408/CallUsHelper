package com.homefix.HomeFix.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordDto {

    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "OTP/Token is required")
    private String token;

    @NotBlank(message = "New password is required")
    @Size(min = 6, max = 40, message = "Password must be at least 6 characters long")
    private String newPassword;
}