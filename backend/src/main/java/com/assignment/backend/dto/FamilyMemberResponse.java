package com.assignment.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Lightweight summary of a family member embedded inside CustomerResponse.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FamilyMemberResponse {

    private Long id;
    private String name;
    private String nic;
    private LocalDate dateOfBirth;
}
