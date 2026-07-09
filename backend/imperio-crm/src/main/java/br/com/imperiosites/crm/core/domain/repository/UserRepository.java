package br.com.imperiosites.crm.core.domain.repository;

import br.com.imperiosites.crm.core.domain.entity.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(UUID id);
    Optional<User> findByEmail(String email);
    Optional<User> findByEmailAndTenantId(String email, UUID tenantId);
    boolean existsByEmail(String email);
    void deleteById(UUID id);
}
