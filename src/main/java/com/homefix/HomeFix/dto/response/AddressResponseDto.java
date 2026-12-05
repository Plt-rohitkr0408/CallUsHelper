package com.homefix.HomeFix.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponseDto {

    private Long id;
    private String streetAddress;
    private String landmark;
    private String city;
    private String state;
    private String postalCode;
    private String addressType;
    private boolean isDefault;
}
