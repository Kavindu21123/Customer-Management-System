package com.assignment.backend.service;

import com.assignment.backend.dto.*;
import com.assignment.backend.model.*;
import com.assignment.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Core business-logic service for Customer operations.
 *
 * Design decisions:
 *  - findByIdWithDetails() uses a single JOIN FETCH query (phones + addresses).
 *  - Family members are fetched in a separate targeted query to avoid cartesian product.
 *  - Bulk-import batches saves in groups of 500 to control heap usage.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CityRepository cityRepository;
    private final CountryRepository countryRepository;

    // ─── CREATE ───────────────────────────────────────────────────────────────

    public CustomerResponse saveCustomer(CustomerRequest req) {
        validateRequest(req);
        if (customerRepository.existsByNic(req.getNic())) {
            throw new RuntimeException("NIC already registered: " + req.getNic());
        }
        Customer customer = buildCustomer(new Customer(), req);
        Customer saved = customerRepository.save(customer);
        return mapToResponse(saved);
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        // Load all customers; acceptable for moderate data sets.
        List<Customer> all = customerRepository.findAll();
        return all.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        // Load family members via dedicated query
        List<Customer> family = customerRepository.findFamilyMembers(id);
        return mapToResponseWithFamily(customer, family);
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> getCustomersWithPagination(Pageable pageable) {
        Page<Customer> page = customerRepository.findAll(pageable);
        List<CustomerResponse> content = page.getContent()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
        return new PageImpl<>(content, pageable, page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> searchByName(String name) {
        return customerRepository.findByNameContainingIgnoreCase(name)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CustomerResponse searchByNic(String nic) {
        Customer c = customerRepository.findByNic(nic)
                .orElseThrow(() -> new RuntimeException("Customer not found with NIC: " + nic));
        return mapToResponse(c);
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    public CustomerResponse updateCustomer(Long id, CustomerRequest req) {
        validateRequest(req);
        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));

        if (customerRepository.existsByNicAndIdNot(req.getNic(), id)) {
            throw new RuntimeException("NIC already registered by another customer: " + req.getNic());
        }

        buildCustomer(existing, req);
        Customer saved = customerRepository.save(existing);
        return mapToResponse(saved);
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    public void deleteCustomer(Long id) {
        Customer c = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        customerRepository.delete(c);
    }

    // ─── BULK IMPORT ──────────────────────────────────────────────────────────

    /**
     * Bulk-import customers from a pre-parsed list of requests.
     * Processes in batches of 500 to keep heap usage bounded.
     * Duplicate NICs produce per-row errors but do NOT abort the whole import.
     */
    public BulkImportResult bulkImport(List<CustomerRequest> requests) {
        int total = requests.size();
        int success = 0;
        List<String> errors = new ArrayList<>();

        final int BATCH_SIZE = 500;
        for (int i = 0; i < total; i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, total);
            List<CustomerRequest> batch = requests.subList(i, end);
            for (int j = 0; j < batch.size(); j++) {
                int rowNum = i + j + 2; // 1-indexed + header row
                CustomerRequest req = batch.get(j);
                try {
                    validateRequest(req);
                    if (customerRepository.existsByNic(req.getNic())) {
                        // Update existing instead of failing
                        Customer existing = customerRepository.findByNic(req.getNic()).get();
                        buildCustomer(existing, req);
                        customerRepository.save(existing);
                    } else {
                        Customer c = buildCustomer(new Customer(), req);
                        customerRepository.save(c);
                    }
                    success++;
                } catch (Exception e) {
                    errors.add("Row " + rowNum + ": " + e.getMessage());
                }
            }
        }

        return new BulkImportResult(total, success, total - success, errors);
    }

    // ─── PRIVATE HELPERS ──────────────────────────────────────────────────────

    private void validateRequest(CustomerRequest req) {
        if (req.getPhoneNumbers() != null) {
            for (String phone : req.getPhoneNumbers()) {
                if (phone != null && !phone.trim().isEmpty() && !phone.trim().matches("^[0-9]{10}$")) {
                    throw new RuntimeException("Phone number must be exactly 10 digits: " + phone);
                }
            }
        }
        if (req.getFamilyMemberNics() != null) {
            for (String nic : req.getFamilyMemberNics()) {
                if (nic != null && !nic.trim().isEmpty() && !nic.trim().matches("^([0-9]{9}[vVxX]|[0-9]{12})$")) {
                    throw new RuntimeException("Family member NIC format is invalid: " + nic);
                }
            }
        }
    }

    private Customer buildCustomer(Customer customer, CustomerRequest req) {
        customer.setName(req.getName());
        customer.setDateOfBirth(req.getDateOfBirth());
        customer.setNic(req.getNic());

        // ── Phone numbers ──
        customer.getPhoneNumbers().clear();
        if (req.getPhoneNumbers() != null) {
            req.getPhoneNumbers().forEach(num -> {
                PhoneNumber ph = new PhoneNumber(num, customer);
                customer.getPhoneNumbers().add(ph);
            });
        }

        // ── Addresses ──
        customer.getAddresses().clear();
        if (req.getAddresses() != null) {
            req.getAddresses().forEach(ar -> {
                Address address = new Address();
                address.setAddressLine1(ar.getAddressLine1());
                address.setAddressLine2(ar.getAddressLine2());
                address.setCustomer(customer);
                if (ar.getCountryName() != null && !ar.getCountryName().trim().isEmpty()) {
                    Country country = countryRepository.findByNameIgnoreCase(ar.getCountryName().trim())
                            .orElseGet(() -> {
                                Country nc = new Country();
                                nc.setName(ar.getCountryName().trim());
                                return countryRepository.save(nc);
                            });
                    address.setCountry(country);

                    if (ar.getCityName() != null && !ar.getCityName().trim().isEmpty()) {
                        City city = cityRepository.findByNameIgnoreCaseAndCountryId(ar.getCityName().trim(), country.getId())
                                .orElseGet(() -> {
                                    City nci = new City();
                                    nci.setName(ar.getCityName().trim());
                                    nci.setCountry(country);
                                    return cityRepository.save(nci);
                                });
                        address.setCity(city);
                    }
                }
                customer.getAddresses().add(address);
            });
        }

        // ── Family members ──
        customer.getFamilyMembers().clear();
        if (req.getFamilyMemberNics() != null) {
            req.getFamilyMemberNics().forEach(fNic -> {
                String nicTrimmed = fNic.trim();
                if (!nicTrimmed.isEmpty() && !nicTrimmed.equalsIgnoreCase(customer.getNic())) { // prevent self-reference
                    Customer fm = customerRepository.findByNic(nicTrimmed)
                            .orElseThrow(() -> new RuntimeException("Family member not found with NIC: " + nicTrimmed));
                    customer.getFamilyMembers().add(fm);
                }
            });
        }

        return customer;
    }

    private CustomerResponse mapToResponse(Customer c) {
        List<String> phones = c.getPhoneNumbers().stream()
                .map(PhoneNumber::getNumber).collect(Collectors.toList());

        List<AddressResponse> addresses = c.getAddresses().stream()
                .map(a -> new AddressResponse(
                        a.getId(),
                        a.getAddressLine1(),
                        a.getAddressLine2(),
                        a.getCity() != null ? a.getCity().getName() : null,
                        a.getCountry() != null ? a.getCountry().getName() : null
                )).collect(Collectors.toList());

        List<FamilyMemberResponse> family = c.getFamilyMembers().stream()
                .map(fm -> new FamilyMemberResponse(fm.getId(), fm.getName(), fm.getNic(), fm.getDateOfBirth()))
                .collect(Collectors.toList());

        return new CustomerResponse(c.getId(), c.getName(), c.getDateOfBirth(), c.getNic(),
                phones, addresses, family);
    }

    private CustomerResponse mapToResponseWithFamily(Customer c, List<Customer> family) {
        List<String> phones = c.getPhoneNumbers().stream()
                .map(PhoneNumber::getNumber).collect(Collectors.toList());

        List<AddressResponse> addresses = c.getAddresses().stream()
                .map(a -> new AddressResponse(
                        a.getId(),
                        a.getAddressLine1(),
                        a.getAddressLine2(),
                        a.getCity() != null ? a.getCity().getName() : null,
                        a.getCountry() != null ? a.getCountry().getName() : null
                )).collect(Collectors.toList());

        List<FamilyMemberResponse> familyResp = family.stream()
                .map(fm -> new FamilyMemberResponse(fm.getId(), fm.getName(), fm.getNic(), fm.getDateOfBirth()))
                .collect(Collectors.toList());

        return new CustomerResponse(c.getId(), c.getName(), c.getDateOfBirth(), c.getNic(),
                phones, addresses, familyResp);
    }
}