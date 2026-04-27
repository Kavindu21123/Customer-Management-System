package com.assignment.backend.repository;

import com.assignment.backend.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Customer aggregate.
 * Uses JOIN FETCH to avoid N+1 queries when loading collections.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByNameContainingIgnoreCase(String name);

    Optional<Customer> findByNic(String nic);

    boolean existsByNic(String nic);

    boolean existsByNicAndIdNot(String nic, Long id);

    Page<Customer> findAll(Pageable pageable);



    /**
     * Fetch family members for a given customer in one query.
     * Checks both sides of the many-to-many join table to simulate a bidirectional relationship.
     */
    @Query("SELECT DISTINCT c FROM Customer c WHERE c.id IN " +
           "(SELECT fm.id FROM Customer curr JOIN curr.familyMembers fm WHERE curr.id = :id) " +
           "OR c.id IN " +
           "(SELECT curr.id FROM Customer curr JOIN curr.familyMembers fm WHERE fm.id = :id)")
    List<Customer> findFamilyMembers(@Param("id") Long id);


}