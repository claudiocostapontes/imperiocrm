package br.com.imperiosites.crm.infrastructure.integration.whatsapp;

import br.com.imperiosites.crm.infrastructure.integration.whatsapp.dto.WhatsAppApiResponse;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.dto.WhatsAppMessageRequest.TemplateComponent;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(name = "whatsapp-api", url = "${whatsapp.api.url:https://graph.facebook.com/v18.0}")
public interface WhatsAppCloudApiClient {

    @PostMapping("/{phoneNumberId}/messages")
    WhatsAppApiResponse sendMessage(
            @PathVariable("phoneNumberId") String phoneNumberId,
            @RequestBody Map<String, Object> request,
            @RequestHeader("Authorization") String auth);

    @PostMapping("/{phoneNumberId}/templates")
    WhatsAppApiResponse createTemplate(
            @PathVariable("phoneNumberId") String phoneNumberId,
            @RequestBody Map<String, Object> request,
            @RequestHeader("Authorization") String auth);

    @GetMapping("/{phoneNumberId}/message_templates")
    WhatsAppApiResponse listTemplates(
            @PathVariable("phoneNumberId") String phoneNumberId,
            @RequestHeader("Authorization") String auth);
}
