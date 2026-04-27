package com.assignment.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Outbound DTO for an address returned inside CustomerResponse.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {

    private Long id;
    private String addressLine1;
    private String addressLine2;
    private String cityName;
    private String countryName;
}
