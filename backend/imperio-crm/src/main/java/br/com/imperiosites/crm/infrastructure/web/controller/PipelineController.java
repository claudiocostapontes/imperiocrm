package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.domain.entity.PipelineStage;
import br.com.imperiosites.crm.core.usecase.PipelineUseCase;
import br.com.imperiosites.crm.infrastructure.web.dto.request.PipelineRequest.*;
import br.com.imperiosites.crm.infrastructure.web.dto.response.PipelineResponse;
import br.com.imperiosites.crm.infrastructure.web.dto.response.PipelineResponse.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Pipeline Comercial")
@RestController
@RequestMapping("/api/pipeline")
@PreAuthorize("isAuthenticated()")
public class PipelineController {

    private final PipelineUseCase pipelineUseCase;

    public PipelineController(PipelineUseCase pipelineUseCase) {
        this.pipelineUseCase = pipelineUseCase;
    }

    @Operation(summary = "Get full pipeline with all stages and deals (kanban data)")
    @GetMapping
    public ResponseEntity<PipelineResponse.FullPipelineResponse> getPipeline() {
        return ResponseEntity.ok(pipelineUseCase.getPipeline());
    }

    @Operation(summary = "Get pipeline summary KPIs")
    @GetMapping("/summary")
    public ResponseEntity<PipelineSummaryResponse> getSummary() {
        return ResponseEntity.ok(pipelineUseCase.getPipelineSummary());
    }

    @Operation(summary = "List all stages")
    @GetMapping("/stages")
    public ResponseEntity<List<PipelineStage>> getStages() {
        return ResponseEntity.ok(pipelineUseCase.getStages());
    }

    @Operation(summary = "Create a new stage")
    @PostMapping("/stages")
    public ResponseEntity<PipelineStage> createStage(@Valid @RequestBody CreateStageRequest request) {
        var stage = pipelineUseCase.createStage(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(stage);
    }

    @Operation(summary = "Update a stage")
    @PutMapping("/stages/{id}")
    public ResponseEntity<PipelineStage> updateStage(@PathVariable UUID id,
                                                      @Valid @RequestBody UpdateStageRequest request) {
        return ResponseEntity.ok(pipelineUseCase.updateStage(id, request));
    }

    @Operation(summary = "Reorder stages")
    @PutMapping("/stages/reorder")
    public ResponseEntity<List<PipelineStage>> reorderStages(@RequestBody List<UUID> stageIds) {
        return ResponseEntity.ok(pipelineUseCase.reorderStages(stageIds));
    }

    @Operation(summary = "Delete a stage (only if empty)")
    @DeleteMapping("/stages/{id}")
    public ResponseEntity<Void> deleteStage(@PathVariable UUID id) {
        pipelineUseCase.deleteStage(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get deal with activities")
    @GetMapping("/deals/{id}")
    public ResponseEntity<DealDetailResponse> getDealById(@PathVariable UUID id) {
        return ResponseEntity.ok(pipelineUseCase.getDealById(id));
    }

    @Operation(summary = "Create a new deal")
    @PostMapping("/deals")
    public ResponseEntity<DealResponse> createDeal(@Valid @RequestBody CreateDealRequest request) {
        var deal = pipelineUseCase.createDeal(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(deal);
    }

    @Operation(summary = "Update a deal")
    @PutMapping("/deals/{id}")
    public ResponseEntity<DealResponse> updateDeal(@PathVariable UUID id,
                                                    @Valid @RequestBody UpdateDealRequest request) {
        return ResponseEntity.ok(pipelineUseCase.updateDeal(id, request));
    }

    @Operation(summary = "Move deal to another stage")
    @PostMapping("/deals/{id}/move")
    public ResponseEntity<Void> moveDeal(@PathVariable UUID id,
                                          @Valid @RequestBody MoveDealRequest request) {
        pipelineUseCase.moveDeal(id, request.targetStageId(), request.newPosition());
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Close deal as won")
    @PostMapping("/deals/{id}/won")
    public ResponseEntity<Void> closeDealWon(@PathVariable UUID id) {
        pipelineUseCase.closeDealWon(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Close deal as lost")
    @PostMapping("/deals/{id}/lost")
    public ResponseEntity<Void> closeDealLost(@PathVariable UUID id,
                                               @RequestBody Map<String, String> body) {
        pipelineUseCase.closeDealLost(id, body.get("reason"));
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Delete a deal")
    @DeleteMapping("/deals/{id}")
    public ResponseEntity<Void> deleteDeal(@PathVariable UUID id) {
        pipelineUseCase.deleteDeal(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get deal activity history")
    @GetMapping("/deals/{id}/activities")
    public ResponseEntity<List<DealActivityResponse>> getDealActivities(@PathVariable UUID id) {
        return ResponseEntity.ok(pipelineUseCase.getDealActivities(id));
    }
}
