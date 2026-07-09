package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.domain.entity.Contract;
import br.com.imperiosites.crm.core.usecase.ContractUseCase;
import br.com.imperiosites.crm.shared.enums.ContractStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Contratos")
@RestController
@RequestMapping("/api/contracts")
@PreAuthorize("isAuthenticated()")
public class ContractController {

    private final ContractUseCase contractUseCase;

    public ContractController(ContractUseCase contractUseCase) {
        this.contractUseCase = contractUseCase;
    }

    @Operation(summary = "List contracts with optional status filter")
    @GetMapping
    public ResponseEntity<List<Contract>> list(@RequestParam(required = false) ContractStatus status) {
        return ResponseEntity.ok(contractUseCase.getContracts(status));
    }

    @Operation(summary = "Get contract by id")
    @GetMapping("/{id}")
    public ResponseEntity<Contract> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(contractUseCase.getContractById(id));
    }

    @Operation(summary = "Generate contract from an accepted proposal")
    @PostMapping("/from-proposal/{proposalId}")
    public ResponseEntity<Contract> generateFromProposal(@PathVariable UUID proposalId) {
        var contract = contractUseCase.generateContractFromProposal(proposalId);
        return ResponseEntity.status(HttpStatus.CREATED).body(contract);
    }

    @Operation(summary = "Sign a contract")
    @PostMapping("/{id}/sign")
    public ResponseEntity<Contract> sign(@PathVariable UUID id,
                                          @RequestParam String signerName,
                                          @RequestParam String signerEmail) {
        var contract = contractUseCase.signContract(id, signerName, signerEmail);
        return ResponseEntity.ok(contract);
    }
}
