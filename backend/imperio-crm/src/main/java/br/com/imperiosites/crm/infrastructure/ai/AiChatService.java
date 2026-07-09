package br.com.imperiosites.crm.infrastructure.ai;

import br.com.imperiosites.crm.core.domain.entity.AiConversation;
import br.com.imperiosites.crm.core.domain.repository.AiConversationRepository;
import br.com.imperiosites.crm.shared.enums.AgentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatService.class);

    private final ChatClient.Builder chatClientBuilder;
    private final AiConversationRepository conversationRepository;
    private final AgentPromptFactory promptFactory;

    public AiChatService(
            ChatClient.Builder chatClientBuilder,
            AiConversationRepository conversationRepository,
            AgentPromptFactory promptFactory) {
        this.chatClientBuilder = chatClientBuilder;
        this.conversationRepository = conversationRepository;
        this.promptFactory = promptFactory;
    }

    public AiConversation chat(AgentType agentType, String userMessage, UUID tenantId, UUID userId) {
        String systemPrompt = promptFactory.getSystemPrompt(agentType);

        ChatClient chatClient = chatClientBuilder.build();

        String response = chatClient.prompt()
                .system(systemPrompt)
                .user(userMessage)
                .call()
                .content();

        int estimatedTokens = (userMessage.length() + response.length()) / 4;

        var conversation = new AiConversation(
                UUID.randomUUID(),
                tenantId,
                userId,
                agentType,
                userMessage,
                response,
                estimatedTokens,
                "gpt-4o",
                LocalDateTime.now()
        );

        log.info("AI chat completed - tenant={}, agent={}, tokens={}", tenantId, agentType, estimatedTokens);

        return conversationRepository.save(conversation);
    }
}
