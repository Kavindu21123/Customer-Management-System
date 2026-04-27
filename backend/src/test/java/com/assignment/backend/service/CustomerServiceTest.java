package com.assignment.backend.service;

import com.assignment.backend.dto.CustomerRequest;
import com.assignment.backend.dto.CustomerResponse;
import com.assignment.backend.model.Customer;
import com.assignment.backend.repository.CityRepository;
import com.assignment.backend.repository.CountryRepository;
import com.assignment.backend.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CustomerService using Mockito.
 * The repository layer is fully mocked – no DB required.
 */
@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CityRepository cityRepository;

    @Mock
    private CountryRepository countryRepository;

    @InjectMocks
    private CustomerService customerService;

    private CustomerRequest validRequest;
    private Customer savedCustomer;

    @BeforeEach
    void setUp() {
        validRequest = new CustomerRequest();
        validRequest.setName("John Doe");
        validRequest.setDateOfBirth(LocalDate.of(1990, 5, 15));
        validRequest.setNic("990515001V");
        validRequest.setPhoneNumbers(java.util.Collections.singletonList("0771234567"));
        validRequest.setAddresses(new ArrayList<>());
        validRequest.setFamilyMemberNics(new ArrayList<>());

        savedCustomer = new Customer();
        savedCustomer.setId(1L);
        savedCustomer.setName("John Doe");
        savedCustomer.setDateOfBirth(LocalDate.of(1990, 5, 15));
        savedCustomer.setNic("990515001V");
    }

    // ─── CREATE ───────────────────────────────────────────────────────────────

    @Test
    void saveCustomer_success() {
        when(customerRepository.existsByNic(anyString())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        CustomerResponse response = customerService.saveCustomer(validRequest);

        assertNotNull(response);
        assertEquals("John Doe", response.getName());
        assertEquals("990515001V", response.getNic());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void saveCustomer_duplicateNic_throwsException() {
        when(customerRepository.existsByNic("990515001V")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> customerService.saveCustomer(validRequest));

        assertTrue(ex.getMessage().contains("NIC already registered"));
        verify(customerRepository, never()).save(any());
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    @Test
    void getAllCustomers_returnsAllMapped() {
        when(customerRepository.findAll()).thenReturn(java.util.Collections.singletonList(savedCustomer));

        List<CustomerResponse> result = customerService.getAllCustomers();

        assertEquals(1, result.size());
        assertEquals("990515001V", result.get(0).getNic());
    }

    @Test
    void getCustomerById_found() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(savedCustomer));
        when(customerRepository.findFamilyMembers(1L)).thenReturn(Collections.emptyList());

        CustomerResponse response = customerService.getCustomerById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
    }

    @Test
    void getCustomerById_notFound_throwsException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> customerService.getCustomerById(99L));
        assertTrue(ex.getMessage().contains("Customer not found"));
    }

    @Test
    void searchByNic_found() {
        when(customerRepository.findByNic("990515001V")).thenReturn(Optional.of(savedCustomer));

        CustomerResponse response = customerService.searchByNic("990515001V");

        assertEquals("John Doe", response.getName());
    }

    @Test
    void searchByNic_notFound_throwsException() {
        when(customerRepository.findByNic("NOTEXIST")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> customerService.searchByNic("NOTEXIST"));
    }

    @Test
    void searchByName_returnsList() {
        when(customerRepository.findByNameContainingIgnoreCase("John")).thenReturn(java.util.Collections.singletonList(savedCustomer));

        List<CustomerResponse> result = customerService.searchByName("John");

        assertEquals(1, result.size());
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    @Test
    void updateCustomer_success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(savedCustomer));
        when(customerRepository.existsByNicAndIdNot(anyString(), anyLong())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        CustomerResponse response = customerService.updateCustomer(1L, validRequest);

        assertNotNull(response);
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void updateCustomer_nicConflict_throwsException() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(savedCustomer));
        when(customerRepository.existsByNicAndIdNot("990515001V", 1L)).thenReturn(true);

        assertThrows(RuntimeException.class, () -> customerService.updateCustomer(1L, validRequest));
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    @Test
    void deleteCustomer_success() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(savedCustomer));
        doNothing().when(customerRepository).delete(any(Customer.class));

        assertDoesNotThrow(() -> customerService.deleteCustomer(1L));
        verify(customerRepository).delete(savedCustomer);
    }

    @Test
    void deleteCustomer_notFound_throwsException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> customerService.deleteCustomer(99L));
    }

    // ─── BULK ─────────────────────────────────────────────────────────────────

    @Test
    void bulkImport_allSuccess() {
        when(customerRepository.existsByNic(anyString())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(savedCustomer);

        List<CustomerRequest> requests = java.util.Collections.singletonList(validRequest);
        com.assignment.backend.dto.BulkImportResult result = customerService.bulkImport(requests);

        assertEquals(1, result.getTotalRows());
        assertEquals(1, result.getSuccessCount());
        assertEquals(0, result.getFailureCount());
    }
}
