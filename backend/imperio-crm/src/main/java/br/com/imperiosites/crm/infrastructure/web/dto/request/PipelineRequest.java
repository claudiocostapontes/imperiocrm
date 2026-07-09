package br.com.imperiosites.crm.infrastructure.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public final class PipelineRequest {

    private PipelineRequest() {}

    public record CreateDealRequest(
            @NotBlank String title,
            String description,
            BigDecimal value,
            String currency,
            Integer probability,
            LocalDate expectedCloseDate,
            UUID companyId,
            UUID personId,
            @NotNull UUID pipelineStageId,
            String source
    ) {}

    public record UpdateDealRequest(
            String title,
            String description,
            BigDecimal value,
            String currency,
            Integer probability,
            LocalDate expectedCloseDate,
            UUID companyId,
            UUID personId,
            UUID pipelineStageId,
            String source
    ) {}

    public record CreateStageRequest(
            @NotBlank String name,
            String color,
            BigDecimal probability
    ) {}

    public record UpdateStageRequest(
            String name,
            String description,
            String color,
            BigDecimal probability
    ) {}

    public record MoveDealRequest(
            @NotNull UUID targetStageId,
            Integer newPosition
    ) {}
}
