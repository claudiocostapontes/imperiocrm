package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.repository.AiConversationRepository;
import br.com.imperiosites.crm.core.domain.repository.UserRepository;
import br.com.imperiosites.crm.infrastructure.ai.AiChatService;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.security.jwt.JwtAuthenticationToken;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AiRequest.ChatRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AiResponse.ChatResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AiResponse.ConversationStats;
import br.com.imperiosites.crm.shared.enums.AgentType;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AiChatUseCase {

    private static final Logger log = LoggerFactory.getLogger(AiChatUseCase.class);

    private final AiChatService chatService;
    private final AiConversationRepository conversationRepository;
    private final UserRepository userRepository;

    public AiChatUseCase(AiChatService chatService, AiConversationRepository conversationRepository,
                         UserRepository userRepository) {
        this.chatService = chatService;
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
    }

    public ChatResponse chat(ChatRequest request) {
        var tenantId = getTenantId();
        var userId = getCurrentUserId();

        var conversation = chatService.chat(request.agentType(), request.message(), tenantId, userId);

        return new ChatResponse(
                conversation.response(),
                conversation.agentType(),
                conversation.tokensUsed(),
                conversation.model(),
                conversation.createdAt()
        );
    }

    public List<ChatResponse> getHistory(AgentType type, Pageable pageable) {
        var tenantId = getTenantId();

        if (type != null) {
            return conversationRepository.findByTenantIdAndAgentType(tenantId, type, pageable).stream()
                    .map(c -> new ChatResponse(c.response(), c.agentType(), c.tokensUsed(), c.model(), c.createdAt()))
                    .toList();
        }

        return conversationRepository.findByTenantIdAndUserId(tenantId, null, pageable).stream()
                .map(c -> new ChatResponse(c.response(), c.agentType(), c.tokensUsed(), c.model(), c.createdAt()))
                .toList();
    }

    public ConversationStats getConversationStats() {
        var tenantId = getTenantId();
        return new ConversationStats(conversationRepository.countByTenantId(tenantId));
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return UUID.fromString(String.valueOf(tid));
    }

    private UUID getCurrentUserId() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) return null;

        String email = (String) authentication.getPrincipal();
        var tenantId = getTenantId();

        return userRepository.findByEmailAndTenantId(email, tenantId)
                .map(user -> user.id())
                .orElse(null);
    }
}
