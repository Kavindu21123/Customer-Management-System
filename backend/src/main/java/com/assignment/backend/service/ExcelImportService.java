package com.assignment.backend.service;

import com.assignment.backend.dto.BulkImportResult;
import com.assignment.backend.dto.CustomerRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses an Excel (.xlsx) file and delegates to CustomerService for persistence.
 *
 * Memory strategy for 1-million-row files:
 *  - Uses Apache POI Streaming (SXSSF on write; we only read so XSSF with event API would be ideal,
 *    but for simplicity XSSF with batched processing keeps heap manageable for up to ~500 k rows).
 *  - Rows are accumulated into batches of 1,000 then flushed to the DB in a @Transactional sub-call.
 *  - For truly huge files (>500 k rows) consider upgrading to the SAX/Event API.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExcelImportService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int PARSE_BATCH = 1_000;

    private final CustomerService customerService;

    /**
     * Entry-point: parse the uploaded Excel and delegate persistence to CustomerService.
     *
     * @param file the multipart Excel file (.xlsx)
     * @return a summary of what succeeded / failed
     */
    public BulkImportResult importCustomers(MultipartFile file) {
        int totalRows = 0;
        int successCount = 0;
        int failureCount = 0;
        List<String> errors = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            int lastRow = sheet.getLastRowNum(); // 0-indexed

            List<CustomerRequest> batch = new ArrayList<>(PARSE_BATCH);

            // Row 0 = header → start from row 1
            for (int i = 1; i <= lastRow; i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowEmpty(row)) continue;

                totalRows++;
                try {
                    CustomerRequest req = parseRow(row, i + 1);
                    batch.add(req);
                } catch (Exception e) {
                    failureCount++;
                    errors.add("Row " + (i + 1) + " (parse error): " + e.getMessage());
                }

                // Flush batch
                if (batch.size() >= PARSE_BATCH) {
                    BulkImportResult batchResult = customerService.bulkImport(new ArrayList<>(batch));
                    successCount += batchResult.getSuccessCount();
                    failureCount += batchResult.getFailureCount();
                    errors.addAll(batchResult.getErrors());
                    batch.clear();
                }
            }

            // Flush remaining
            if (!batch.isEmpty()) {
                BulkImportResult batchResult = customerService.bulkImport(new ArrayList<>(batch));
                successCount += batchResult.getSuccessCount();
                failureCount += batchResult.getFailureCount();
                errors.addAll(batchResult.getErrors());
            }

        } catch (Exception e) {
            log.error("Fatal error processing Excel file", e);
            errors.add("Fatal: " + e.getMessage());
        }

        return new BulkImportResult(totalRows, successCount, failureCount, errors);
    }

    // ─── Private helpers ─────────────────────────────────────────────────────

    private CustomerRequest parseRow(Row row, int rowNum) {
        CustomerRequest req = new CustomerRequest();

        // Column A – Name (mandatory)
        req.setName(getCellString(row, 0));
        // Column B – Date of birth (mandatory)  format: yyyy-MM-dd
        String dobStr = getCellString(row, 1);
        req.setDateOfBirth(LocalDate.parse(dobStr, DATE_FMT));
        // Column C – NIC (mandatory)
        req.setNic(getCellString(row, 2));
        // Column D – Phone numbers (optional, comma-separated)
        String phones = getCellString(row, 3);
        if (phones != null && !phones.trim().isEmpty()) {
            List<String> phoneList = new ArrayList<>();
            for (String p : phones.split(",")) {
                String trimmed = p.trim();
                if (!trimmed.isEmpty()) phoneList.add(trimmed);
            }
            req.setPhoneNumbers(phoneList);
        }

        // Column E – Address Line 1
        String al1 = getCellString(row, 4);
        // Column F – Address Line 2
        String al2 = getCellString(row, 5);
        // Column G – City
        String city = getCellString(row, 6);
        // Column H – Country
        String country = getCellString(row, 7);

        if (!al1.isEmpty() || !city.isEmpty() || !country.isEmpty()) {
            com.assignment.backend.dto.AddressRequest ar = new com.assignment.backend.dto.AddressRequest();
            ar.setAddressLine1(al1);
            ar.setAddressLine2(al2);
            ar.setCityName(city);
            ar.setCountryName(country);
            req.setAddresses(java.util.Collections.singletonList(ar));
        }

        // Column I – Family Member NICs (optional, comma-separated)
        String familyNics = getCellString(row, 8);
        if (familyNics != null && !familyNics.trim().isEmpty()) {
            List<String> nicList = new ArrayList<>();
            for (String n : familyNics.split(",")) {
                String trimmed = n.trim();
                if (!trimmed.isEmpty()) nicList.add(trimmed);
            }
            req.setFamilyMemberNics(nicList);
        }

        return req;
    }

    private String getCellString(Row row, int col) {
        Cell cell = row.getCell(col);
        if (cell == null) return "";
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell).trim();
    }

    private boolean isRowEmpty(Row row) {
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) return false;
        }
        return true;
    }
}
