package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.TicketComment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketCommentRepository {
    TicketComment save(TicketComment comment);
    Optional<TicketComment> findById(UUID id);
    List<TicketComment> findByTicketId(UUID ticketId);
    void deleteById(UUID id);
}
