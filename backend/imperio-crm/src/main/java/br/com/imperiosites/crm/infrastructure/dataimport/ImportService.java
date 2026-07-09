package br.com.imperiosites.crm.infrastructure.dataimport;

import br.com.imperiosites.crm.core.domain.entity.Person;
import br.com.imperiosites.crm.core.domain.valueobject.Address;
import br.com.imperiosites.crm.infrastructure.persistence.entity.PersonEntity;
import br.com.imperiosites.crm.infrastructure.persistence.repository.PersonJpaRepository;
import br.com.imperiosites.crm.shared.enums.PersonStatus;
import br.com.imperiosites.crm.shared.exception.DomainException;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ImportService {

    private static final Logger log = LoggerFactory.getLogger(ImportService.class);
    private static final String[] SUPPORTED_COLUMNS = {
            "name", "email", "phone", "mobile", "company", "position",
            "department", "tags", "notes", "city", "state"
    };

    private final PersonJpaRepository personJpaRepository;

    public ImportService(PersonJpaRepository personJpaRepository) {
        this.personJpaRepository = personJpaRepository;
    }

    public ImportResult importCsv(MultipartFile file, UUID companyId, UUID tenantId) {
        List<String> errors = new ArrayList<>();
        int totalRows = 0;
        int importedCount = 0;
        int skippedCount = 0;

        try (CSVReader reader = new CSVReader(new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)))) {

            String[] header = reader.readNext();
            if (header == null) {
                return new ImportResult(0, 0, 0, List.of("Empty CSV file"));
            }

            Map<String, Integer> columnMap = buildColumnMap(header);
            validateRequiredColumns(columnMap, errors);

            if (columnMap.containsKey("__error__")) {
                return new ImportResult(0, 0, 0, errors);
            }

            String[] line;
            while ((line = reader.readNext()) != null) {
                totalRows++;
                try {
                    Person person = parseRow(line, columnMap, companyId, tenantId);
                    personJpaRepository.save(new PersonEntity(person));
                    importedCount++;
                } catch (Exception e) {
                    skippedCount++;
                    errors.add("Row %d: %s".formatted(totalRows, e.getMessage()));
                }
            }
        } catch (IOException e) {
            throw new DomainException("Failed to read CSV file: " + e.getMessage(), e);
        } catch (CsvValidationException e) {
            throw new DomainException("CSV validation error: " + e.getMessage(), e);
        }

        return new ImportResult(totalRows, importedCount, skippedCount, errors);
    }

    public ImportResult importExcel(MultipartFile file, UUID companyId, UUID tenantId) {
        List<String> errors = new ArrayList<>();
        int totalRows = 0;
        int importedCount = 0;
        int skippedCount = 0;

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                return new ImportResult(0, 0, 0, List.of("Empty Excel file"));
            }

            String[] header = new String[headerRow.getLastCellNum()];
            for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                Cell cell = headerRow.getCell(i);
                header[i] = cell != null ? cell.toString().trim().toLowerCase() : "";
            }

            Map<String, Integer> columnMap = buildColumnMap(header);
            validateRequiredColumns(columnMap, errors);

            if (columnMap.containsKey("__error__")) {
                return new ImportResult(0, 0, 0, errors);
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                totalRows++;
                try {
                    String[] line = new String[headerRow.getLastCellNum()];
                    for (int j = 0; j < headerRow.getLastCellNum(); j++) {
                        Cell cell = row.getCell(j);
                        line[j] = cell != null ? cell.toString().trim() : "";
                    }
                    Person person = parseRow(line, columnMap, companyId, tenantId);
                    personJpaRepository.save(new PersonEntity(person));
                    importedCount++;
                } catch (Exception e) {
                    skippedCount++;
                    errors.add("Row %d: %s".formatted(totalRows, e.getMessage()));
                }
            }
        } catch (IOException e) {
            throw new DomainException("Failed to read Excel file: " + e.getMessage(), e);
        }

        return new ImportResult(totalRows, importedCount, skippedCount, errors);
    }

    private Map<String, Integer> buildColumnMap(String[] header) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < header.length; i++) {
            String col = header[i].trim().toLowerCase().replace(" ", "_");
            map.put(col, i);
        }
        return map;
    }

    private void validateRequiredColumns(Map<String, Integer> columnMap, List<String> errors) {
        if (!columnMap.containsKey("name")) {
            errors.add("Required column 'name' not found");
            columnMap.put("__error__", 0);
        }
    }

    private Person parseRow(String[] line, Map<String, Integer> columnMap,
                            UUID companyId, UUID tenantId) {
        String name = getCell(line, columnMap, "name");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }

        String email = getCell(line, columnMap, "email");
        String phone = getCell(line, columnMap, "phone");
        String mobile = getCell(line, columnMap, "mobile");
        String position = getCell(line, columnMap, "position");
        String department = getCell(line, columnMap, "department");
        String notes = getCell(line, columnMap, "notes");
        String city = getCell(line, columnMap, "city");
        String state = getCell(line, columnMap, "state");

        Set<String> tags = new HashSet<>();
        String tagsStr = getCell(line, columnMap, "tags");
        if (tagsStr != null && !tagsStr.isBlank()) {
            Collections.addAll(tags, tagsStr.split("[,;]"));
        }

        Address address = null;
        if (city != null && !city.isBlank() && state != null && !state.isBlank()) {
            address = new Address(
                    getCell(line, columnMap, "company") != null ? getCell(line, columnMap, "company") : "",
                    "", "", "", city, state, "", "Brasil", null, null);
        }

        var now = LocalDateTime.now();
        return new Person(
                UUID.randomUUID(), tenantId, companyId, name.trim(),
                email != null ? email.trim() : null,
                phone, mobile, null, null, null, position, department,
                address, null, tags, notes, PersonStatus.LEAD, now, now);
    }

    private String getCell(String[] line, Map<String, Integer> columnMap, String col) {
        Integer idx = columnMap.get(col);
        if (idx == null || idx >= line.length) return null;
        String val = line[idx];
        return (val != null && !val.isBlank()) ? val.trim() : null;
    }
}
