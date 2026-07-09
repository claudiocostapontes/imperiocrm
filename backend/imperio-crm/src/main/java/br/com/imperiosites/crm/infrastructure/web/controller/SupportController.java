package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.usecase.SupportUseCase;
import br.com.imperiosites.crm.infrastructure.web.dto.request.SupportRequest.AddCommentRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.SupportRequest.AssignRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.SupportRequest.CreateTicketRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.SupportRequest.StatusRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.SupportRequest.UpdateTicketRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.SupportResponse.SlaReportResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.SupportResponse.SupportDashboardResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.SupportResponse.TicketCommentResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.SupportResponse.TicketResponse;
import br.com.imperiosites.crm.shared.enums.TicketPriority;
import br.com.imperiosites.crm.shared.enums.TicketStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Suporte")
@RestController
@RequestMapping("/api/support")
@PreAuthorize("isAuthenticated()")
public class SupportController {

    private final SupportUseCase supportUseCase;

    public SupportController(SupportUseCase supportUseCase) {
        this.supportUseCase = supportUseCase;
    }

    @Operation(summary = "List tickets with optional filters")
    @GetMapping
    public ResponseEntity<List<TicketResponse>> list(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) UUID assignedTo) {
        var tickets = supportUseCase.getTickets(status, priority, assignedTo);
        return ResponseEntity.ok(tickets.stream().map(TicketResponse::from).toList());
    }

    @Operation(summary = "Get dashboard data")
    @GetMapping("/dashboard")
    public ResponseEntity<SupportDashboardResponse> dashboard() {
        return ResponseEntity.ok(supportUseCase.getDashboard());
    }

    @Operation(summary = "Get ticket by id with comments")
    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getById(@PathVariable UUID id) {
        var ticket = supportUseCase.getTicketById(id);
        var comments = supportUseCase.getCommentsByTicketId(id);
        return ResponseEntity.ok(TicketResponse.withComments(ticket, comments));
    }

    @Operation(summary = "Create a new ticket")
    @PostMapping
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody CreateTicketRequest request) {
        var ticket = supportUseCase.createTicket(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(TicketResponse.from(ticket));
    }

    @Operation(summary = "Update a ticket")
    @PutMapping("/{id}")
    public ResponseEntity<TicketResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTicketRequest request) {
        var ticket = supportUseCase.updateTicket(id, request);
        return ResponseEntity.ok(TicketResponse.from(ticket));
    }

    @Operation(summary = "Assign ticket to a user")
    @PostMapping("/{id}/assign")
    public ResponseEntity<TicketResponse> assign(
            @PathVariable UUID id,
            @Valid @RequestBody AssignRequest request) {
        var ticket = supportUseCase.assignTicket(id, request.userId());
        return ResponseEntity.ok(TicketResponse.from(ticket));
    }

    @Operation(summary = "Change ticket status")
    @PostMapping("/{id}/status")
    public ResponseEntity<TicketResponse> changeStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusRequest request) {
        var status = TicketStatus.valueOf(request.status().toUpperCase());
        var ticket = supportUseCase.changeStatus(id, status);
        return ResponseEntity.ok(TicketResponse.from(ticket));
    }

    @Operation(summary = "Add comment to ticket")
    @PostMapping("/{id}/comments")
    public ResponseEntity<TicketCommentResponse> addComment(
            @PathVariable UUID id,
            @Valid @RequestBody AddCommentRequest request) {
        var comment = supportUseCase.addComment(id, request.content(), request.isInternal());
        return ResponseEntity.status(HttpStatus.CREATED).body(TicketCommentResponse.from(comment));
    }

    @Operation(summary = "Get SLA report")
    @GetMapping("/sla-report")
    public ResponseEntity<SlaReportResponse> slaReport() {
        return ResponseEntity.ok(supportUseCase.getSlaReport());
    }
}
