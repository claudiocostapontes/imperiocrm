package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.Company;
import br.com.imperiosites.crm.core.domain.entity.Person;
import br.com.imperiosites.crm.core.domain.entity.Proposal;
import br.com.imperiosites.crm.core.domain.entity.ProposalItem;
import br.com.imperiosites.crm.core.domain.repository.ProposalRepository;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.pdf.PdfGenerationService;
import br.com.imperiosites.crm.infrastructure.persistence.entity.CompanyEntity;
import br.com.imperiosites.crm.infrastructure.persistence.entity.PersonEntity;
import br.com.imperiosites.crm.infrastructure.persistence.repository.CompanyJpaRepository;
import br.com.imperiosites.crm.infrastructure.persistence.repository.PersonJpaRepository;
import br.com.imperiosites.crm.infrastructure.web.dto.request.ProposalRequest.CreateProposalItem;
import br.com.imperiosites.crm.infrastructure.web.dto.request.ProposalRequest.CreateProposalRequest;
import br.com.imperiosites.crm.shared.enums.ProposalStatus;
import br.com.imperiosites.crm.shared.exception.DomainException;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProposalUseCase {

    private final ProposalRepository proposalRepository;
    private final CompanyJpaRepository companyJpaRepository;
    private final PersonJpaRepository personJpaRepository;
    private final PdfGenerationService pdfGenerationService;

    public ProposalUseCase(ProposalRepository proposalRepository,
                           CompanyJpaRepository companyJpaRepository,
                           PersonJpaRepository personJpaRepository,
                           PdfGenerationService pdfGenerationService) {
        this.proposalRepository = proposalRepository;
        this.companyJpaRepository = companyJpaRepository;
        this.personJpaRepository = personJpaRepository;
        this.pdfGenerationService = pdfGenerationService;
    }

    public Proposal createProposal(CreateProposalRequest request) {
        var tenantId = getTenantId();
        var proposalId = UUID.randomUUID();

        var items = new ArrayList<ProposalItem>();
        BigDecimal totalValue = BigDecimal.ZERO;
        if (request.items() != null) {
            for (CreateProposalItem reqItem : request.items()) {
                var itemTotal = reqItem.quantity().multiply(reqItem.unitPrice());
                var item = new ProposalItem(
                        UUID.randomUUID(), proposalId, reqItem.description(),
                        reqItem.quantity(), reqItem.unitPrice(), itemTotal, LocalDateTime.now());
                items.add(item);
                totalValue = totalValue.add(itemTotal);
            }
        }

        var proposal = new Proposal(
                proposalId, tenantId, request.dealId(), request.companyId(),
                request.personId(), request.title(), request.description(),
                totalValue, ProposalStatus.DRAFT, request.validUntil(), null, null,
                items, LocalDateTime.now(), LocalDateTime.now());

        return proposalRepository.save(proposal);
    }

    public Proposal updateProposalStatus(UUID id, ProposalStatus status) {
        var proposal = getProposalOrThrow(id);
        if (proposal.status() == ProposalStatus.ACCEPTED || proposal.status() == ProposalStatus.REJECTED) {
            throw new DomainException("Cannot change status of a " + proposal.status().name().toLowerCase() + " proposal");
        }
        var updated = new Proposal(
                proposal.id(), proposal.tenantId(), proposal.dealId(), proposal.companyId(),
                proposal.personId(), proposal.title(), proposal.description(), proposal.totalValue(),
                status, proposal.validUntil(), proposal.pdfUrl(), proposal.createdBy(),
                proposal.items(), proposal.createdAt(), LocalDateTime.now());
        return proposalRepository.save(updated);
    }

    public Proposal generatePdf(UUID id) {
        var proposal = getProposalOrThrow(id);

        Company company = null;
        if (proposal.companyId() != null) {
            company = companyJpaRepository.findById(proposal.companyId())
                    .map(CompanyEntity::toDomain)
                    .orElse(null);
        }
        Person person = null;
        if (proposal.personId() != null) {
            person = personJpaRepository.findById(proposal.personId())
                    .map(PersonEntity::toDomain)
                    .orElse(null);
        }

        var pdfBytes = pdfGenerationService.generateProposalPdf(proposal, company, person);
        var pdfUrl = pdfGenerationService.savePdf(proposal.id(), pdfBytes);

        var updated = new Proposal(
                proposal.id(), proposal.tenantId(), proposal.dealId(), proposal.companyId(),
                proposal.personId(), proposal.title(), proposal.description(), proposal.totalValue(),
                proposal.status(), proposal.validUntil(), pdfUrl, proposal.createdBy(),
                proposal.items(), proposal.createdAt(), LocalDateTime.now());
        return proposalRepository.save(updated);
    }

    public Proposal sendProposal(UUID id) {
        return updateProposalStatus(id, ProposalStatus.SENT);
    }

    @Transactional(readOnly = true)
    public List<Proposal> getProposals(ProposalStatus status, LocalDate dateFrom, LocalDate dateTo) {
        var tenantId = getTenantId();
        if (status != null) {
            return proposalRepository.findByTenantIdAndStatus(tenantId, status);
        }
        if (dateFrom != null && dateTo != null) {
            return proposalRepository.findByTenantIdAndCreatedAtBetween(
                    tenantId, dateFrom.atStartOfDay(), dateTo.plusDays(1).atStartOfDay());
        }
        return proposalRepository.findByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public Proposal getProposalById(UUID id) {
        return getProposalOrThrow(id);
    }

    public void deleteProposal(UUID id) {
        var proposal = getProposalOrThrow(id);
        proposalRepository.deleteById(proposal.id());
    }

    private Proposal getProposalOrThrow(UUID id) {
        return proposalRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Proposal", id));
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return UUID.fromString(String.valueOf(tid));
    }
}
