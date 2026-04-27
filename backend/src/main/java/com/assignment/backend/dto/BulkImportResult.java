package com.assignment.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result DTO returned after a bulk import operation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkImportResult {

    private int totalRows;
    private int successCount;
    private int failureCount;
    private java.util.List<String> errors;
}
