package com.assignment.backend.controller;

import com.assignment.backend.dto.CustomerRequest;
import com.assignment.backend.dto.CustomerResponse;
import com.assignment.backend.service.CustomerService;
import com.assignment.backend.service.ExcelImportService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Slice test for CustomerController using MockMvc.
 * Only the web layer is loaded; services are mocked.
 */
@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @MockBean
    private ExcelImportService excelImportService;

    private ObjectMapper objectMapper;
    private CustomerResponse sampleResponse;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        sampleResponse = new CustomerResponse(
                1L, "Jane Smith", LocalDate.of(1992, 3, 20), "920320001V",
                java.util.Collections.singletonList("0777654321"), new ArrayList<>(), new ArrayList<>()
        );
    }

    @Test
    void createCustomer_returns201() throws Exception {
        CustomerRequest req = buildRequest();
        when(customerService.saveCustomer(any(CustomerRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nic").value("920320001V"));
    }

    @Test
    void createCustomer_missingName_returns400() throws Exception {
        CustomerRequest req = buildRequest();
        req.setName("");

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllCustomers_returns200() throws Exception {
        when(customerService.getAllCustomers()).thenReturn(java.util.Collections.singletonList(sampleResponse));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getById_found_returns200() throws Exception {
        when(customerService.getCustomerById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getById_notFound_returns400() throws Exception {
        when(customerService.getCustomerById(99L)).thenThrow(new RuntimeException("Customer not found with id: 99"));

        mockMvc.perform(get("/api/customers/99"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateCustomer_returns200() throws Exception {
        CustomerRequest req = buildRequest();
        when(customerService.updateCustomer(eq(1L), any(CustomerRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Jane Smith"));
    }

    @Test
    void deleteCustomer_returns204() throws Exception {
        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void searchByName_returns200() throws Exception {
        when(customerService.searchByName("Jane")).thenReturn(java.util.Collections.singletonList(sampleResponse));

        mockMvc.perform(get("/api/customers/search").param("name", "Jane"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Jane Smith"));
    }

    @Test
    void searchByNic_returns200() throws Exception {
        when(customerService.searchByNic("920320001V")).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/customers/nic/920320001V"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nic").value("920320001V"));
    }

    // ─── helpers ──────────────────────────────────────────────────────────────

    private CustomerRequest buildRequest() {
        CustomerRequest r = new CustomerRequest();
        r.setName("Jane Smith");
        r.setDateOfBirth(LocalDate.of(1992, 3, 20));
        r.setNic("920320001V");
        r.setPhoneNumbers(java.util.Collections.singletonList("0777654321"));
        r.setAddresses(Collections.emptyList());
        r.setFamilyMemberNics(Collections.emptyList());
        return r;
    }
}
