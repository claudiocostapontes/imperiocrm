package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.Contract;
import br.com.imperiosites.crm.core.domain.entity.Proposal;
import br.com.imperiosites.crm.core.domain.repository.ContractRepository;
import br.com.imperiosites.crm.core.domain.repository.ProposalRepository;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.signature.EletronicSignatureService;
import br.com.imperiosites.crm.shared.enums.ContractStatus;
import br.com.imperiosites.crm.shared.enums.ProposalStatus;
import br.com.imperiosites.crm.shared.exception.DomainException;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ContractUseCase {

    private final ContractRepository contractRepository;
    private final ProposalRepository proposalRepository;
    private final EletronicSignatureService signatureService;

    public ContractUseCase(ContractRepository contractRepository,
                           ProposalRepository proposalRepository,
                           EletronicSignatureService signatureService) {
        this.contractRepository = contractRepository;
        this.proposalRepository = proposalRepository;
        this.signatureService = signatureService;
    }

    public Contract generateContractFromProposal(UUID proposalId) {
        var proposal = proposalRepository.findById(proposalId)
                .orElseThrow(() -> new NotFoundException("Proposal", proposalId));

        if (proposal.status() != ProposalStatus.ACCEPTED) {
            throw new DomainException("Contract can only be generated from an accepted proposal");
        }

        var existingContract = contractRepository.findByProposalId(proposalId);
        if (existingContract.isPresent()) {
            throw new DomainException("A contract already exists for this proposal");
        }

        var tenantId = getTenantId();
        var contractContent = buildContractContent(proposal);

        var contract = new Contract(
                UUID.randomUUID(), tenantId, proposalId, proposal.companyId(),
                "Contrato - " + proposal.title(), contractContent,
                ContractStatus.DRAFT, 1, null, null, null,
                LocalDateTime.now(), LocalDateTime.now());

        return contractRepository.save(contract);
    }

    public Contract signContract(UUID contractId, String signerName, String signerEmail) {
        var contract = getContractOrThrow(contractId);

        if (contract.status() == ContractStatus.SIGNED) {
            throw new DomainException("Contract is already signed");
        }
        if (contract.status() == ContractStatus.CANCELLED || contract.status() == ContractStatus.EXPIRED) {
            throw new DomainException("Cannot sign a " + contract.status().name().toLowerCase() + " contract");
        }

        var signatureToken = signatureService.generateSignatureLink(contractId);
        signatureService.signDocument(contractId, signerName, signerEmail, signatureToken);

        var updated = new Contract(
                contract.id(), contract.tenantId(), contract.proposalId(), contract.companyId(),
                contract.title(), contract.content(), ContractStatus.SIGNED, contract.version(),
                LocalDateTime.now(), signerName, signatureToken,
                contract.createdAt(), LocalDateTime.now());

        return contractRepository.save(updated);
    }

    @Transactional(readOnly = true)
    public List<Contract> getContracts(ContractStatus status) {
        var tenantId = getTenantId();
        if (status != null) {
            return contractRepository.findByTenantIdAndStatus(tenantId, status);
        }
        return contractRepository.findByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public Contract getContractById(UUID id) {
        return getContractOrThrow(id);
    }

    private String buildContractContent(Proposal proposal) {
        var sb = new StringBuilder();
        sb.append("CONTRATO DE PRESTAÇÃO DE SERVIÇOS\n\n");
        sb.append("Título: ").append(proposal.title()).append("\n\n");
        if (proposal.description() != null) {
            sb.append("Descrição: ").append(proposal.description()).append("\n\n");
        }
        sb.append("Valor Total: R$ ").append(String.format("%.2f", proposal.totalValue())).append("\n\n");
        sb.append("Itens:\n");
        if (proposal.items() != null) {
            for (var item : proposal.items()) {
                sb.append("- ").append(item.description())
                        .append(" | Qtd: ").append(item.quantity())
                        .append(" | V. Unit: R$ ").append(String.format("%.2f", item.unitPrice()))
                        .append(" | Total: R$ ").append(String.format("%.2f", item.total()))
                        .append("\n");
            }
        }
        sb.append("\n\n");
        sb.append("Este contrato é regido pelas leis brasileiras.\n");
        sb.append("As partes elegem o foro da comarca competente para dirimir quaisquer dúvidas.\n");
        return sb.toString();
    }

    private Contract getContractOrThrow(UUID id) {
        return contractRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Contract", id));
    }

    private UUID getTenantId() {
        var tid = TenantContext.getTenantId();
        if (tid == null) throw new NotFoundException("Tenant context not found");
        return tid;
    }
}
