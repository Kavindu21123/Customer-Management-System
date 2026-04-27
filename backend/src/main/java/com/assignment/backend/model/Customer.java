package com.assignment.backend.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer entity – central aggregate of the system.
 * Relationships:
 *  - One customer → many phone numbers   (ORPHAN_REMOVAL)
 *  - One customer → many addresses        (ORPHAN_REMOVAL)
 *  - One customer → many family members   (self-referential M2M via join table)
 */
@Entity
@Table(name = "customer")
@Data
@NoArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @NotNull(message = "Date of birth is required")
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @NotBlank(message = "NIC is required")
    @Column(name = "nic", nullable = false, unique = true, length = 20)
    private String nic;

    /** Multiple phone numbers – optional */
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<PhoneNumber> phoneNumbers = new ArrayList<>();

    /** Multiple addresses – optional */
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Address> addresses = new ArrayList<>();

    /**
     * Family-member relationship (bi-directional, self-referential).
     * We store pairs in customer_family so that we only query this join table.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "customer_family",
        joinColumns = @JoinColumn(name = "customer_id"),
        inverseJoinColumns = @JoinColumn(name = "family_member_id")
    )
    private List<Customer> familyMembers = new ArrayList<>();
}