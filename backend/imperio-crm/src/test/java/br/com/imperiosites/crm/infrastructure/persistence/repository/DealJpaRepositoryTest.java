package br.com.imperiosites.crm.infrastructure.persistence.repository;

import br.com.imperiosites.crm.infrastructure.persistence.entity.DealEntity;
import br.com.imperiosites.crm.infrastructure.persistence.entity.PipelineStageEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import br.com.imperiosites.crm.core.domain.entity.PipelineStage;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class DealJpaRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("test_imperio_crm")
            .withUsername("test")
            .withPassword("test");

    @Autowired
    private DealJpaRepository dealJpaRepository;

    @Autowired
    private PipelineStageJpaRepository pipelineStageJpaRepository;

    private UUID tenantId;
    private UUID stageId;
    private UUID otherStageId;

    @BeforeEach
    void setUp() {
        dealJpaRepository.deleteAll();
        pipelineStageJpaRepository.deleteAll();

        tenantId = UUID.randomUUID();
        stageId = UUID.randomUUID();
        otherStageId = UUID.randomUUID();

        var now = LocalDateTime.now();
        pipelineStageJpaRepository.save(new PipelineStageEntity(
                new PipelineStage(stageId, tenantId, "Proposta", null,
                        0, "#3B82F6", BigDecimal.valueOf(30), now, now)
        ));
        pipelineStageJpaRepository.save(new PipelineStageEntity(
                new PipelineStage(otherStageId, tenantId, "Negociação", null,
                        1, "#8B5CF6", BigDecimal.valueOf(60), now, now)
        ));
    }

    @Test
    void shouldSaveAndFindDeal() {
        var deal = createDealEntity("Deal Teste", stageId, BigDecimal.valueOf(10000));

        var saved = dealJpaRepository.save(deal);
        var found = dealJpaRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Deal Teste");
        assertThat(found.get().getTenantId()).isEqualTo(tenantId);
        assertThat(found.get().getPipelineStageId()).isEqualTo(stageId);
        assertThat(found.get().getValue()).isEqualByComparingTo(BigDecimal.valueOf(10000));
        assertThat(found.get().getCurrency()).isEqualTo("BRL");
    }

    @Test
    void shouldCountDealsByStage() {
        dealJpaRepository.save(createDealEntity("Deal 1", stageId, BigDecimal.valueOf(5000)));
        dealJpaRepository.save(createDealEntity("Deal 2", stageId, BigDecimal.valueOf(8000)));
        dealJpaRepository.save(createDealEntity("Deal 3", otherStageId, BigDecimal.valueOf(3000)));

        var countStage1 = dealJpaRepository.countByTenantIdAndPipelineStageId(tenantId, stageId);
        var countStage2 = dealJpaRepository.countByTenantIdAndPipelineStageId(tenantId, otherStageId);

        assertThat(countStage1).isEqualTo(2);
        assertThat(countStage2).isEqualTo(1);
    }

    @Test
    void shouldSumValuesByTenant() {
        dealJpaRepository.save(createDealEntity("Deal A", stageId, BigDecimal.valueOf(10000)));
        dealJpaRepository.save(createDealEntity("Deal B", otherStageId, BigDecimal.valueOf(20000)));
        dealJpaRepository.save(createDealEntity("Deal C", stageId, BigDecimal.valueOf(15000)));

        var totalSum = dealJpaRepository.sumByTenantId(tenantId);
        var stageSum = dealJpaRepository.sumValueByTenantIdAndPipelineStageId(tenantId, stageId);

        assertThat(totalSum).isEqualByComparingTo(BigDecimal.valueOf(45000));
        assertThat(stageSum).isEqualByComparingTo(BigDecimal.valueOf(25000));
    }

    @Test
    void shouldFindWonDeals() {
        var won = createDealEntity("Won Deal", stageId, BigDecimal.valueOf(30000));
        won.setClosedAt(LocalDateTime.now());
        won.setLostReason(null);
        won.setProbability(100);

        var lost = createDealEntity("Lost Deal", otherStageId, BigDecimal.valueOf(5000));
        lost.setClosedAt(LocalDateTime.now());
        lost.setLostReason("Budget");
        lost.setProbability(0);

        var open = createDealEntity("Open Deal", stageId, BigDecimal.valueOf(15000));

        dealJpaRepository.save(won);
        dealJpaRepository.save(lost);
        dealJpaRepository.save(open);

        var wonCount = dealJpaRepository.countWonByTenantId(tenantId);
        var wonValue = dealJpaRepository.sumWonValueByTenantId(tenantId);

        assertThat(wonCount).isEqualTo(1);
        assertThat(wonValue).isEqualByComparingTo(BigDecimal.valueOf(30000));
    }

    private DealEntity createDealEntity(String title, UUID stageId, BigDecimal value) {
        var entity = new DealEntity();
        entity.setId(UUID.randomUUID());
        entity.setTenantId(tenantId);
        entity.setPipelineStageId(stageId);
        entity.setTitle(title);
        entity.setDescription("Description for " + title);
        entity.setValue(value);
        entity.setCurrency("BRL");
        entity.setProbability(50);
        entity.setExpectedCloseDate(LocalDate.now().plusMonths(1));
        entity.setSource("WEBSITE");
        return entity;
    }
}
