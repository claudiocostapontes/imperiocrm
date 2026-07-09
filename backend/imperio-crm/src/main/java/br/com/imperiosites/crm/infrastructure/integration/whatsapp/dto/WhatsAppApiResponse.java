package br.com.imperiosites.crm.infrastructure.integration.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record WhatsAppApiResponse(
        @JsonProperty("messaging_product") String messagingProduct,
        @JsonProperty("contacts") List<Contact> contacts,
        @JsonProperty("messages") List<MessageId> messages,
        @JsonProperty("error") ErrorInfo error,
        @JsonProperty("data") List<Map<String, Object>> data
) {
    public record Contact(
            String input,
            @JsonProperty("wa_id") String waId
    ) {}

    public record MessageId(
            String id
    ) {}

    public record ErrorInfo(
            int code,
            String title,
            String message,
            ErrorData errorData
    ) {}

    public record ErrorData(
            String details
    ) {}
}
