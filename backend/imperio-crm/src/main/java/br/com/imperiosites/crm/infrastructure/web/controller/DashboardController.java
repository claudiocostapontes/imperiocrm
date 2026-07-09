package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.usecase.DashboardUseCase;
import br.com.imperiosites.crm.infrastructure.web.dto.response.DashboardResponse.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Dashboard")
@RestController
@RequestMapping("/api/dashboard")
@PreAuthorize("isAuthenticated()")
public class DashboardController {

    private final DashboardUseCase dashboardUseCase;

    @Autowired
    public DashboardController(DashboardUseCase dashboardUseCase) {
        this.dashboardUseCase = dashboardUseCase;
    }

    @Operation(summary = "Get full dashboard data with all KPIs")
    @GetMapping
    public ResponseEntity<FullDashboardResponse> getDashboardData() {
        return ResponseEntity.ok(dashboardUseCase.getDashboardData());
    }

    @Operation(summary = "Get summary cards only (lighter endpoint)")
    @GetMapping("/summary")
    public ResponseEntity<SummaryCardsResponse> getSummary() {
        return ResponseEntity.ok(dashboardUseCase.getSummary());
    }

    @Operation(summary = "Get monthly revenue/expense chart data (last 12 months)")
    @GetMapping("/chart")
    public ResponseEntity<List<MonthlyChartData>> getChartData() {
        return ResponseEntity.ok(dashboardUseCase.getChartData());
    }

    @Operation(summary = "Get pipeline summary with deals per stage")
    @GetMapping("/pipeline")
    public ResponseEntity<PipelineSummaryResponse> getPipelineSummary() {
        return ResponseEntity.ok(dashboardUseCase.getPipelineSummary());
    }
}
