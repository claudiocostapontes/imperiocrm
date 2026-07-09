package br.com.imperiosites.crm.infrastructure.integration.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.Map;

public final class WhatsAppMessageRequest {

    private WhatsAppMessageRequest() {}

    public record TextMessage(
            @NotBlank @JsonProperty("messaging_product") String messagingProduct,
            @NotBlank @JsonProperty("recipient_type") String recipientType,
            @NotBlank String to,
            @NotBlank String type,
            TextBody text
    ) {
        public static TextMessage create(String to, String textContent) {
            return new TextMessage("whatsapp", "individual", to, "text", new TextBody(textContent));
        }
    }

    public record TextBody(
            @JsonProperty("preview_url") boolean previewUrl,
            String body
    ) {
        public TextBody(String body) {
            this(true, body);
        }
    }

    public record TemplateMessage(
            @NotBlank @JsonProperty("messaging_product") String messagingProduct,
            @NotBlank @JsonProperty("recipient_type") String recipientType,
            @NotBlank String to,
            @NotBlank String type,
            TemplateBody template
    ) {
        public static TemplateMessage create(String to, String templateName, String language,
                                             List<Map<String, Object>> components) {
            return new TemplateMessage("whatsapp", "individual", to, "template",
                    new TemplateBody(templateName, new Language(language), components));
        }
    }

    public record TemplateBody(
            String name,
            Language language,
            List<Map<String, Object>> components
    ) {}

    public record Language(
            String code
    ) {}

    public record WhatsAppTemplateRequest(
            String name,
            String language,
            String category,
            List<TemplateComponent> components
    ) {}

    public record TemplateComponent(
            String type,
            String text,
            List<TemplateButton> buttons,
            List<TemplateParameter> parameters
    ) {
        public TemplateComponent(String type, String text) {
            this(type, text, null, null);
        }
    }

    public record TemplateButton(
            String type,
            String text,
            String phoneNumber
    ) {}

    public record TemplateParameter(
            String type,
            String text
    ) {}
}
