package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.core.domain.entity.TicketComment;
import br.com.imperiosites.crm.core.domain.repository.TicketCommentRepository;
import br.com.imperiosites.crm.infrastructure.persistence.entity.TicketCommentEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class TicketCommentRepositoryAdapter implements TicketCommentRepository {

    private final TicketCommentJpaRepository jpaRepository;

    public TicketCommentRepositoryAdapter(TicketCommentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public TicketComment save(TicketComment comment) {
        return jpaRepository.save(new TicketCommentEntity(comment)).toDomain();
    }

    @Override
    public Optional<TicketComment> findById(UUID id) {
        return jpaRepository.findById(id).map(TicketCommentEntity::toDomain);
    }

    @Override
    public List<TicketComment> findByTicketId(UUID ticketId) {
        return jpaRepository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
                .map(TicketCommentEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
