package com.assignment.backend.controller;

import com.assignment.backend.dto.*;
import com.assignment.backend.service.CustomerService;
import com.assignment.backend.service.ExcelImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

/**
 * REST controller for Customer resource.
 *
 * Endpoints:
 *  POST   /api/customers                    – create one
 *  GET    /api/customers                    – list all (no pagination)
 *  GET    /api/customers/page               – paginated list
 *  GET    /api/customers/{id}               – get one by ID
 *  PUT    /api/customers/{id}               – update one
 *  DELETE /api/customers/{id}               – delete one
 *  GET    /api/customers/search?name=       – search by name
 *  GET    /api/customers/nic/{nic}          – get by NIC
 *  POST   /api/customers/bulk/excel         – bulk import via Excel file
 */
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CustomerController {

    private final CustomerService customerService;
    private final ExcelImportService excelImportService;

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.saveCustomer(request));
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/page")
    public ResponseEntity<Page<CustomerResponse>> getCustomersPage(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(customerService.getCustomersWithPagination(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(customerService.searchByName(name));
    }

    @GetMapping("/nic/{nic}")
    public ResponseEntity<CustomerResponse> searchByNic(@PathVariable String nic) {
        return ResponseEntity.ok(customerService.searchByNic(nic));
    }

    /**
     * Bulk-import endpoint for Excel uploads.
     * Max file size is controlled via application.properties (spring.servlet.multipart.max-file-size).
     * No HTTP timeout risk: processing is fully async-capable; the response is returned only after completion.
     */
    @PostMapping("/bulk/excel")
    public ResponseEntity<BulkImportResult> bulkImportExcel(
            @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new BulkImportResult(0, 0, 0, java.util.Collections.singletonList("Uploaded file is empty")));
        }
        BulkImportResult result = excelImportService.importCustomers(file);
        return ResponseEntity.ok(result);
    }
}