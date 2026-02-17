package com.sms.student.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
class AddressRequest {
    @NotBlank(message = "Address type is required")
    private String addressType; // PERMANENT, CURRENT, CORRESPONDENCE

    @NotBlank(message = "Address line 1 is required")
    private String addressLine1;

    private String addressLine2;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Country is required")
    private String country;

    @NotBlank(message = "Postal code is required")
    private String postalCode;

    private Boolean isPrimary;
}
