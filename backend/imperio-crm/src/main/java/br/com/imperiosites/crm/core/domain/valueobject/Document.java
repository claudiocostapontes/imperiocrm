package br.com.imperiosites.crm.core.domain.valueobject;

import br.com.imperiosites.crm.shared.enums.DocumentType;
import br.com.imperiosites.crm.shared.exception.DomainException;

import java.util.regex.Pattern;

public record Document(String value, DocumentType type) {
    private static final Pattern CPF_PATTERN = Pattern.compile("^\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}$");
    private static final Pattern CNPJ_PATTERN = Pattern.compile("^\\d{2}\\.?\\d{3}\\.?\\d{3}/?\\d{4}-?\\d{2}$");

    public Document {
        if (value == null || value.isBlank()) throw new DomainException("Document value cannot be empty");
        if (type == null) throw new DomainException("Document type cannot be null");
        String cleaned = value.replaceAll("\\D", "");
        if (!isValid(cleaned, type)) throw new DomainException("Invalid document: " + value);
    }

    public String formatted() {
        return switch (type) {
            case CPF -> formatCpf(value.replaceAll("\\D", ""));
            case CNPJ -> formatCnpj(value.replaceAll("\\D", ""));
        };
    }

    public String unformatted() {
        return value.replaceAll("\\D", "");
    }

    private boolean isValid(String numbers, DocumentType docType) {
        return switch (docType) {
            case CPF -> numbers.length() == 11;
            case CNPJ -> numbers.length() == 14;
        };
    }

    private String formatCpf(String cpf) {
        return cpf.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
    }

    private String formatCnpj(String cnpj) {
        return cnpj.replaceAll("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
    }
}
