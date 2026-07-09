package br.com.imperiosites.crm.bootstrap;

import br.com.imperiosites.crm.core.domain.entity.PipelineStage;
import br.com.imperiosites.crm.core.domain.entity.Tenant;
import br.com.imperiosites.crm.core.domain.entity.User;
import br.com.imperiosites.crm.infrastructure.persistence.entity.PipelineStageEntity;
import br.com.imperiosites.crm.infrastructure.persistence.entity.TenantEntity;
import br.com.imperiosites.crm.infrastructure.persistence.entity.UserEntity;
import br.com.imperiosites.crm.infrastructure.persistence.repository.PipelineStageJpaRepository;
import br.com.imperiosites.crm.infrastructure.persistence.repository.TenantJpaRepository;
import br.com.imperiosites.crm.infrastructure.persistence.repository.UserJpaRepository;
import br.com.imperiosites.crm.shared.enums.TenantStatus;
import br.com.imperiosites.crm.shared.enums.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final TenantJpaRepository tenantJpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final PipelineStageJpaRepository pipelineStageJpaRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            TenantJpaRepository tenantJpaRepository,
            UserJpaRepository userJpaRepository,
            PipelineStageJpaRepository pipelineStageJpaRepository,
            PasswordEncoder passwordEncoder) {
        this.tenantJpaRepository = tenantJpaRepository;
        this.userJpaRepository = userJpaRepository;
        this.pipelineStageJpaRepository = pipelineStageJpaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (tenantJpaRepository.existsBySlug("imperio")) {
            log.info("Seed data already exists. Skipping.");
            return;
        }

        log.info("Starting data seeding...");

        Tenant tenant = seedTenant();
        seedAdminUser(tenant);
        seedPipelineStages(tenant);

        log.info("Data seeding completed successfully.");
    }

    private Tenant seedTenant() {
        Tenant tenant = new Tenant(
                UUID.randomUUID(),
                "Império Sites",
                "imperio",
                null,
                "admin@imperiosites.com.br",
                null,
                TenantStatus.ACTIVE,
                "enterprise",
                null,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        TenantEntity entity = new TenantEntity(tenant);
        TenantEntity saved = tenantJpaRepository.save(entity);
        log.info("Default tenant created: {}", saved.getSlug());
        return saved.toDomain();
    }

    private void seedAdminUser(Tenant tenant) {
        String encodedPassword = passwordEncoder.encode("Admin@2025");
        User user = new User(
                UUID.randomUUID(),
                tenant.id(),
                "Administrador",
                "admin@imperiosites.com.br",
                encodedPassword,
                true,
                false,
                null,
                null,
                Set.of(UserRole.SUPER_ADMIN),
                null,
                LocalDateTime.now(),
                LocalDateTime.now(),
                true
        );
        UserEntity entity = new UserEntity(user);
        UserEntity saved = userJpaRepository.save(entity);
        log.info("Default admin user created: {}", saved.getEmail());
    }

    private void seedPipelineStages(Tenant tenant) {
        UUID tenantId = tenant.id();

        PipelineStage[] stages = {
                new PipelineStage(UUID.randomUUID(), tenantId, "Lead", "Primeiro contato com o lead", 0, "#94A3B8", BigDecimal.TEN, LocalDateTime.now(), LocalDateTime.now()),
                new PipelineStage(UUID.randomUUID(), tenantId, "Qualificado", "Lead qualificado com interesse confirmado", 1, "#6366F1", new BigDecimal("25"), LocalDateTime.now(), LocalDateTime.now()),
                new PipelineStage(UUID.randomUUID(), tenantId, "Proposta", "Proposta enviada ao cliente", 2, "#F59E0B", new BigDecimal("50"), LocalDateTime.now(), LocalDateTime.now()),
                new PipelineStage(UUID.randomUUID(), tenantId, "Negociação", "Em negociação com o cliente", 3, "#10B981", new BigDecimal("75"), LocalDateTime.now(), LocalDateTime.now()),
                new PipelineStage(UUID.randomUUID(), tenantId, "Fechado Ganho", "Negócio fechado com sucesso", 4, "#059669", new BigDecimal("100"), LocalDateTime.now(), LocalDateTime.now()),
                new PipelineStage(UUID.randomUUID(), tenantId, "Fechado Perdido", "Negócio perdido", 5, "#EF4444", BigDecimal.ZERO, LocalDateTime.now(), LocalDateTime.now()),
        };

        for (PipelineStage stage : stages) {
            PipelineStageEntity entity = new PipelineStageEntity(stage);
            pipelineStageJpaRepository.save(entity);
        }
        log.info("{} default pipeline stages created.", stages.length);
    }
}
