package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.WhatsAppConversation;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage;
import br.com.imperiosites.crm.core.domain.entity.WhatsAppMessage.MessageType;
import br.com.imperiosites.crm.core.domain.repository.WhatsAppConversationRepository;
import br.com.imperiosites.crm.core.domain.repository.WhatsAppMessageRepository;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.WhatsAppCloudApiClient;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.WhatsAppProperties;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.WhatsAppWebhookService;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.dto.WebhookPayload;
import br.com.imperiosites.crm.infrastructure.integration.whatsapp.dto.WhatsAppApiResponse;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.web.dto.request.WhatsAppRequest.SendMessageRequest;
import br.com.imperiosites.crm.shared.enums.WhatsAppConversationStatus;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageDirection;
import br.com.imperiosites.crm.shared.enums.WhatsAppMessageStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class WhatsAppUseCaseTest {

    @Mock
    private WhatsAppCloudApiClient apiClient;

    @Mock
    private WhatsAppProperties properties;

    @Mock
    private WhatsAppMessageRepository messageRepository;

    @Mock
    private WhatsAppConversationRepository conversationRepository;

    @Mock
    private WhatsAppWebhookService webhookService;

    @InjectMocks
    private WhatsAppUseCase whatsAppUseCase;

    @Captor
    private ArgumentCaptor<WhatsAppMessage> messageCaptor;

    @Captor
    private ArgumentCaptor<WhatsAppConversation> conversationCaptor;

    private static final UUID TENANT_ID = UUID.randomUUID();
    private static final UUID CONVERSATION_ID = UUID.randomUUID();
    private static final String PHONE_NUMBER_ID = "123456789";
    private static final String API_TOKEN = "EAATestToken";
    private static final String TO_NUMBER = "+5511999999999";
    private static final String CONTENT = "Olá, tudo bem?";

    private WhatsAppConversation createConversation() {
        return new WhatsAppConversation(
                CONVERSATION_ID, TENANT_ID, null, null,
                TO_NUMBER, "João", "Última mensagem", 0,
                WhatsAppConversationStatus.ACTIVE, null,
                LocalDateTime.now(), LocalDateTime.now()
        );
    }

    @Test
    void sendMessage_shouldSaveAndSendViaApi() {
        var request = new SendMessageRequest(TO_NUMBER, CONTENT, MessageType.TEXT,
                null, null, null);
        var conversation = createConversation();
        var apiResponse = new WhatsAppApiResponse("whatsapp",
                List.of(new WhatsAppApiResponse.Contact(TO_NUMBER, "5511999999999")),
                List.of(new WhatsAppApiResponse.MessageId("wamid.test123")),
                null, null);

        given(properties.getApiToken()).willReturn(API_TOKEN);
        given(properties.getPhoneNumberId()).willReturn(PHONE_NUMBER_ID);
        given(conversationRepository.findByTenantId(TENANT_ID)).willReturn(List.of());
        given(conversationRepository.save(any(WhatsAppConversation.class))).willReturn(conversation);
        given(apiClient.sendMessage(eq(PHONE_NUMBER_ID), any(Map.class), eq("Bearer " + API_TOKEN)))
                .willReturn(apiResponse);
        given(messageRepository.save(any(WhatsAppMessage.class))).willAnswer(i -> i.getArgument(0));

        try (var mockedTenant = mockStatic(TenantContext.class)) {
            mockedTenant.when(TenantContext::getTenantId).thenReturn(TENANT_ID.toString());

            var result = whatsAppUseCase.sendMessage(request);

            assertThat(result.content()).isEqualTo(CONTENT);
            assertThat(result.toNumber()).isEqualTo(TO_NUMBER);
            assertThat(result.status()).isEqualTo(WhatsAppMessageStatus.SENT);
            assertThat(result.direction()).isEqualTo(WhatsAppMessageDirection.OUTBOUND);
            assertThat(result.waMessageId()).isEqualTo("wamid.test123");

            then(apiClient).should(times(1)).sendMessage(eq(PHONE_NUMBER_ID), any(Map.class),
                    eq("Bearer " + API_TOKEN));
            then(messageRepository).should(times(1)).save(messageCaptor.capture());
            var savedMessage = messageCaptor.getValue();
            assertThat(savedMessage.messageType()).isEqualTo(MessageType.TEXT);
        }
    }

    @Test
    void sendMessage_shouldSaveFailedMessageWhenApiThrows() {
        var request = new SendMessageRequest(TO_NUMBER, CONTENT, MessageType.TEXT,
                null, null, null);
        var conversation = createConversation();

        given(properties.getApiToken()).willReturn(API_TOKEN);
        given(properties.getPhoneNumberId()).willReturn(PHONE_NUMBER_ID);
        given(conversationRepository.findByTenantId(TENANT_ID)).willReturn(List.of());
        given(conversationRepository.save(any(WhatsAppConversation.class))).willReturn(conversation);
        given(apiClient.sendMessage(eq(PHONE_NUMBER_ID), any(Map.class), eq("Bearer " + API_TOKEN)))
                .willThrow(new RuntimeException("API unavailable"));
        given(messageRepository.save(any(WhatsAppMessage.class))).willAnswer(i -> i.getArgument(0));

        try (var mockedTenant = mockStatic(TenantContext.class)) {
            mockedTenant.when(TenantContext::getTenantId).thenReturn(TENANT_ID.toString());

            var result = whatsAppUseCase.sendMessage(request);

            assertThat(result.status()).isEqualTo(WhatsAppMessageStatus.FAILED);
            assertThat(result.direction()).isEqualTo(WhatsAppMessageDirection.OUTBOUND);
        }
    }

    @Test
    void getConversations_shouldReturnList() {
        var conversation = createConversation();

        try (var mockedTenant = mockStatic(TenantContext.class)) {
            mockedTenant.when(TenantContext::getTenantId).thenReturn(TENANT_ID.toString());
            given(conversationRepository.findByTenantId(TENANT_ID)).willReturn(List.of(conversation));

            var result = whatsAppUseCase.getConversations();

            assertThat(result).hasSize(1);
            assertThat(result.getFirst().id()).isEqualTo(CONVERSATION_ID);
            assertThat(result.getFirst().contactNumber()).isEqualTo(TO_NUMBER);
        }
    }

    @Test
    void getMessages_shouldReturnOrderedByDate() {
        var message = new WhatsAppMessage(
                UUID.randomUUID(), TENANT_ID, CONVERSATION_ID,
                TO_NUMBER, PHONE_NUMBER_ID, "Message 1", MessageType.TEXT,
                "wamid.1", WhatsAppMessageStatus.SENT,
                WhatsAppMessageDirection.INBOUND, null,
                LocalDateTime.now(), null, null, LocalDateTime.now());

        given(messageRepository.findByConversationId(CONVERSATION_ID)).willReturn(List.of(message));

        var result = whatsAppUseCase.getMessages(CONVERSATION_ID);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().content()).isEqualTo("Message 1");
    }

    @Test
    void handleWebhook_shouldProcessInboundMessage() {
        var payload = new WebhookPayload("whatsapp_business_account",
                List.of(new WebhookPayload.Entry("entry-id",
                        List.of(new WebhookPayload.Change(
                                new WebhookPayload.Value("whatsapp",
                                        new WebhookPayload.Metadata(PHONE_NUMBER_ID, PHONE_NUMBER_ID),
                                        List.of(new WebhookPayload.Contact(
                                                new WebhookPayload.Profile("João"), "5511999999999")),
                                        List.of(new WebhookPayload.Message(
                                                TO_NUMBER, "wamid.inbound", "1234567890",
                                                new WebhookPayload.Text("Olá, preciso de ajuda!"),
                                                "text", null, null, null)),
                                        null),
                                "messages")))));

        whatsAppUseCase.handleWebhook(payload);

        then(webhookService).should(times(1)).processWebhook(payload);
    }
}
