package com.assignment.backend.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Inbound DTO for creating / updating a Customer.
 */
@Data
public class CustomerRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;

    @NotBlank(message = "NIC is required")
    @javax.validation.constraints.Pattern(regexp = "^([0-9]{9}[vVxX]|[0-9]{12})$", message = "Invalid NIC format. Must be 9 digits followed by V/X, or 12 digits.")
    private String nic;

    /** Optional list of phone number strings */
    private List<String> phoneNumbers = new ArrayList<>();

    /** Optional list of address payloads */
    @Valid
    private List<AddressRequest> addresses = new ArrayList<>();

    /** Optional NICs of existing customers who are family members */
    private List<String> familyMemberNics = new ArrayList<>();
}