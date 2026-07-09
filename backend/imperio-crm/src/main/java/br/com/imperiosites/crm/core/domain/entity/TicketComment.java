package br.com.imperiosites.crm.core.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public record TicketComment(
        UUID id,
        UUID ticketId,
        UUID userId,
        String content,
        boolean isInternal,
        LocalDateTime createdAt
) {
    public TicketComment {
        if (ticketId == null) throw new IllegalArgumentException("ticketId cannot be null");
        if (userId == null) throw new IllegalArgumentException("userId cannot be null");
        if (content == null || content.isBlank()) throw new IllegalArgumentException("content cannot be blank");
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
