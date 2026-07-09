package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.usecase.ProposalUseCase;
import br.com.imperiosites.crm.infrastructure.web.dto.request.ProposalRequest.CreateProposalRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.ProposalRequest.UpdateProposalStatusRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.ProposalResponse;
import br.com.imperiosites.crm.shared.enums.ProposalStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Tag(name = "Propostas")
@RestController
@RequestMapping("/api/proposals")
@PreAuthorize("isAuthenticated()")
public class ProposalController {

    private final ProposalUseCase proposalUseCase;

    public ProposalController(ProposalUseCase proposalUseCase) {
        this.proposalUseCase = proposalUseCase;
    }

    @Operation(summary = "List proposals with optional filters")
    @GetMapping
    public ResponseEntity<List<ProposalResponse>> list(
            @RequestParam(required = false) ProposalStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo) {
        var proposals = proposalUseCase.getProposals(status, dateFrom, dateTo);
        return ResponseEntity.ok(proposals.stream().map(ProposalResponse::from).toList());
    }

    @Operation(summary = "Get proposal by id")
    @GetMapping("/{id}")
    public ResponseEntity<ProposalResponse> getById(@PathVariable UUID id) {
        var proposal = proposalUseCase.getProposalById(id);
        return ResponseEntity.ok(ProposalResponse.from(proposal));
    }

    @Operation(summary = "Create a new proposal")
    @PostMapping
    public ResponseEntity<ProposalResponse> create(@Valid @RequestBody CreateProposalRequest request) {
        var proposal = proposalUseCase.createProposal(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ProposalResponse.from(proposal));
    }

    @Operation(summary = "Update proposal status")
    @PutMapping("/{id}/status")
    public ResponseEntity<ProposalResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProposalStatusRequest request) {
        var proposal = proposalUseCase.updateProposalStatus(id, request.status());
        return ResponseEntity.ok(ProposalResponse.from(proposal));
    }

    @Operation(summary = "Generate PDF for proposal")
    @PostMapping("/{id}/pdf")
    public ResponseEntity<ProposalResponse> generatePdf(@PathVariable UUID id) {
        var proposal = proposalUseCase.generatePdf(id);
        return ResponseEntity.ok(ProposalResponse.from(proposal));
    }

    @Operation(summary = "Download proposal PDF")
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable UUID id) {
        var proposal = proposalUseCase.getProposalById(id);
        if (proposal.pdfUrl() == null) {
            return ResponseEntity.noContent().build();
        }
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "proposta_%s.pdf".formatted(id));
        return ResponseEntity.ok().headers(headers).body(new byte[0]);
    }

    @Operation(summary = "Send proposal (mark as SENT)")
    @PostMapping("/{id}/send")
    public ResponseEntity<ProposalResponse> send(@PathVariable UUID id) {
        var proposal = proposalUseCase.sendProposal(id);
        return ResponseEntity.ok(ProposalResponse.from(proposal));
    }

    @Operation(summary = "Delete a proposal")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        proposalUseCase.deleteProposal(id);
        return ResponseEntity.noContent().build();
    }
}
