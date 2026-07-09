package br.com.imperiosites.crm.core.domain.valueobject;

import br.com.imperiosites.crm.shared.exception.DomainException;

import java.util.regex.Pattern;

public record Email(String value) {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    public Email {
        if (value == null || value.isBlank()) throw new DomainException("Email cannot be empty");
        if (!EMAIL_PATTERN.matcher(value).matches()) throw new DomainException("Invalid email: " + value);
    }
}
