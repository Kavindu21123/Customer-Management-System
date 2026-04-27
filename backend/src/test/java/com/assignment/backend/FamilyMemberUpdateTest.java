package com.assignment.backend;

import com.assignment.backend.dto.CustomerRequest;
import com.assignment.backend.dto.CustomerResponse;
import com.assignment.backend.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class FamilyMemberUpdateTest {

    @Autowired
    private CustomerService customerService;

    @Test
    public void testUpdateFamilyMember() {
        // Create Customer A
        CustomerRequest reqA = new CustomerRequest();
        reqA.setName("test 1");
        long randomNic1 = (long)(Math.random() * 1000000000000L);
        reqA.setNic(String.format("%012d", randomNic1));
        reqA.setDateOfBirth(LocalDate.of(1990, 1, 1));
        CustomerResponse resA = customerService.saveCustomer(reqA);

        // Create Customer B (test 2) initially with NO family members
        CustomerRequest reqB = new CustomerRequest();
        reqB.setName("test 2");
        long randomNic2 = (long)(Math.random() * 1000000000000L);
        reqB.setNic(String.format("%012d", randomNic2));
        reqB.setDateOfBirth(LocalDate.of(1995, 1, 1));
        CustomerResponse resB = customerService.saveCustomer(reqB);

        // Fetch B to ensure no family members
        CustomerResponse fetchedB = customerService.getCustomerById(resB.getId());
        assertEquals(0, fetchedB.getFamilyMembers().size());

        // Update Customer B to add Customer A's NIC
        reqB.setFamilyMemberNics(Collections.singletonList(resA.getNic()));
        customerService.updateCustomer(resB.getId(), reqB);

        // Fetch B again and check
        CustomerResponse fetchedBAgain = customerService.getCustomerById(resB.getId());
        assertEquals(1, fetchedBAgain.getFamilyMembers().size(), "test 2 should have 1 family member!");
        assertEquals(resA.getNic(), fetchedBAgain.getFamilyMembers().get(0).getNic());
    }
}
