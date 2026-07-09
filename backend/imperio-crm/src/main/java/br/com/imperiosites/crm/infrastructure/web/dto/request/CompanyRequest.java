package br.com.imperiosites.crm.infrastructure.web.dto.request;

import br.com.imperiosites.crm.shared.enums.DocumentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public final class CompanyRequest {

    private CompanyRequest() {}

    public record CreateCompanyRequest(
            @NotBlank String tradeName,
            String legalName,
            String documentNumber,
            DocumentType documentType,
            @Email String email,
            String phone,
            String website,
            String category,
            Set<String> tags
    ) {}

    public record UpdateCompanyRequest(
            String tradeName,
            String legalName,
            String documentNumber,
            DocumentType documentType,
            @Email String email,
            String phone,
            String website,
            String category,
            Set<String> tags
    ) {}
}
