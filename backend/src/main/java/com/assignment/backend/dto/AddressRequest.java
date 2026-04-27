package com.assignment.backend.dto;

import lombok.Data;

/**
 * Inbound DTO for an address within a CustomerRequest.
 */
@Data
public class AddressRequest {

    private String addressLine1;
    private String addressLine2;

    /** Master-data City name */
    private String cityName;

    /** Master-data Country name */
    private String countryName;
}
