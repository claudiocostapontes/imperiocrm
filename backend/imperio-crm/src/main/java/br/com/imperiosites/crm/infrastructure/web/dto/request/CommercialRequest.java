package br.com.imperiosites.crm.infrastructure.web.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public final class CommercialRequest {

    private CommercialRequest() {}

    public record AnalyzeSiteRequest(
            @NotBlank String url,
            UUID companyId
    ) {}
}
