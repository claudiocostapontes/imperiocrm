package br.com.imperiosites.crm.infrastructure.web.dto.request;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage.MessageType;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public final class WhatsAppRequest {

    private WhatsAppRequest() {}

    public record SendMessageRequest(
            @NotBlank @JsonProperty("to_number") String toNumber,
            @NotBlank String content,
            @NotNull @JsonProperty("message_type") MessageType messageType,
            @JsonProperty("conversation_id") UUID conversationId,
            @JsonProperty("person_id") UUID personId,
            @JsonProperty("company_id") UUID companyId
    ) {}

    public record CreateTemplateRequest(
            @NotBlank String name,
            @NotBlank String language,
            String category,
            @NotBlank @JsonProperty("body_content") String bodyContent
    ) {}
}
