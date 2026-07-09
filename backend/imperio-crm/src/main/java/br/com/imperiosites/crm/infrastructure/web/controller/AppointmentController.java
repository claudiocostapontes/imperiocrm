package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.usecase.AppointmentUseCase;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AppointmentRequest.CreateAppointmentRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AppointmentRequest.UpdateAppointmentRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AppointmentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Tag(name = "Agenda")
@RestController
@RequestMapping("/api/agenda")
@PreAuthorize("isAuthenticated()")
public class AppointmentController {

    private final AppointmentUseCase appointmentUseCase;

    public AppointmentController(AppointmentUseCase appointmentUseCase) {
        this.appointmentUseCase = appointmentUseCase;
    }

    @Operation(summary = "List appointments in a date range")
    @GetMapping
    public ResponseEntity<List<AppointmentResponse>> list(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @RequestParam(required = false) UUID userId) {
        var appointments = appointmentUseCase.getCalendarData(start, end, userId);
        return ResponseEntity.ok(appointments.stream().map(AppointmentResponse::from).toList());
    }

    @Operation(summary = "Get upcoming appointments")
    @GetMapping("/upcoming")
    public ResponseEntity<List<AppointmentResponse>> getUpcoming(
            @RequestParam(defaultValue = "7") int days) {
        var appointments = appointmentUseCase.getUpcomingAppointments(days);
        return ResponseEntity.ok(appointments.stream().map(AppointmentResponse::from).toList());
    }

    @Operation(summary = "Get appointment by id")
    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getById(@PathVariable UUID id) {
        var appointment = appointmentUseCase.getAppointmentById(id);
        return ResponseEntity.ok(AppointmentResponse.from(appointment));
    }

    @Operation(summary = "Create a new appointment")
    @PostMapping
    public ResponseEntity<AppointmentResponse> create(@Valid @RequestBody CreateAppointmentRequest request) {
        var appointment = appointmentUseCase.createAppointment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(AppointmentResponse.from(appointment));
    }

    @Operation(summary = "Update an appointment")
    @PutMapping("/{id}")
    public ResponseEntity<AppointmentResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAppointmentRequest request) {
        var appointment = appointmentUseCase.updateAppointment(id, request);
        return ResponseEntity.ok(AppointmentResponse.from(appointment));
    }

    @Operation(summary = "Cancel an appointment")
    @PostMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponse> cancel(@PathVariable UUID id) {
        var appointment = appointmentUseCase.cancelAppointment(id);
        return ResponseEntity.ok(AppointmentResponse.from(appointment));
    }

    @Operation(summary = "Complete an appointment")
    @PostMapping("/{id}/complete")
    public ResponseEntity<AppointmentResponse> complete(@PathVariable UUID id) {
        var appointment = appointmentUseCase.completeAppointment(id);
        return ResponseEntity.ok(AppointmentResponse.from(appointment));
    }

    @Operation(summary = "Sync all appointments with Google Calendar")
    @PostMapping("/sync/google")
    public ResponseEntity<Void> syncGoogle() {
        appointmentUseCase.syncWithGoogle();
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Sync all appointments with Outlook Calendar")
    @PostMapping("/sync/outlook")
    public ResponseEntity<Void> syncOutlook() {
        appointmentUseCase.syncWithOutlook();
        return ResponseEntity.ok().build();
    }
}
