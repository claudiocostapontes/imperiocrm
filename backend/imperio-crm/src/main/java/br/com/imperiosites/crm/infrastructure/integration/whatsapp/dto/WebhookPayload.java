package br.com.imperiosites.crm.infrastructure.integration.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record WebhookPayload(
        @JsonProperty("object") String object,
        @JsonProperty("entry") List<Entry> entry
) {
    public record Entry(
            String id,
            List<Change> changes
    ) {}

    public record Change(
            Value value,
            String field
    ) {}

    public record Value(
            @JsonProperty("messaging_product") String messagingProduct,
            @JsonProperty("metadata") Metadata metadata,
            @JsonProperty("contacts") List<Contact> contacts,
            @JsonProperty("messages") List<Message> messages,
            @JsonProperty("statuses") List<Status> statuses
    ) {}

    public record Metadata(
            @JsonProperty("display_phone_number") String displayPhoneNumber,
            @JsonProperty("phone_number_id") String phoneNumberId
    ) {}

    public record Contact(
            Profile profile,
            @JsonProperty("wa_id") String waId
    ) {}

    public record Profile(
            String name
    ) {}

    public record Message(
            String from,
            String id,
            String timestamp,
            Text text,
            String type,
            Image image,
            Document document,
            Context context
    ) {}

    public record Text(
            String body
    ) {}

    public record Image(
            String id,
            String mimeType,
            String sha256,
            String link
    ) {}

    public record Document(
            String id,
            String mimeType,
            String sha256,
            String link,
            String filename
    ) {}

    public record Context(
            String from,
            String id
    ) {}

    public record Status(
            String id,
            String status,
            String timestamp,
            @JsonProperty("recipient_id") String recipientId,
            @JsonProperty("conversation") Conversation conversation,
            @JsonProperty("pricing") Pricing pricing
    ) {}

    public record Conversation(
            String id,
            String origin
    ) {}

    public record Pricing(
            String billable,
            String pricingModel,
            String category
    ) {}
}
