package br.com.imperiosites.crm.infrastructure.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendDealUpdate(UUID tenantId, UUID dealId, String eventType) {
        messagingTemplate.convertAndSend(
                "/topic/deals/" + tenantId,
                Map.of("type", eventType, "dealId", dealId, "tenantId", tenantId)
        );
    }

    public void sendTicketUpdate(UUID tenantId, UUID ticketId, String eventType) {
        messagingTemplate.convertAndSend(
                "/topic/tickets/" + tenantId,
                Map.of("type", eventType, "ticketId", ticketId, "tenantId", tenantId)
        );
    }

    public void sendWhatsAppMessage(UUID tenantId, UUID conversationId) {
        messagingTemplate.convertAndSend(
                "/topic/whatsapp/" + tenantId,
                Map.of("type", "NEW_MESSAGE", "conversationId", conversationId, "tenantId", tenantId)
        );
    }

    public void sendDashboardUpdate(UUID tenantId) {
        messagingTemplate.convertAndSend(
                "/topic/dashboard/" + tenantId,
                Map.of("type", "DASHBOARD_UPDATE", "tenantId", tenantId)
        );
    }
}
