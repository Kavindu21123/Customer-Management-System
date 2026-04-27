package com.assignment.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Outbound DTO returned to the client for customer reads.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {

    private Long id;
    private String name;
    private LocalDate dateOfBirth;
    private String nic;
    private List<String> phoneNumbers;
    private List<AddressResponse> addresses;
    private List<FamilyMemberResponse> familyMembers;
}