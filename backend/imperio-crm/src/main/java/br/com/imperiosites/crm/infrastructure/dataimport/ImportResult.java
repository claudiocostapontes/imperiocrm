package br.com.imperiosites.crm.infrastructure.dataimport;

import java.util.List;

public record ImportResult(
        int totalRows,
        int importedCount,
        int skippedCount,
        List<String> errors
) {}
