package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.core.usecase.AuthUseCase;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AuthRequest.CreateTenantRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AuthRequest.LoginRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AuthRequest.RefreshTokenRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AuthResponse.AuthResponseDto;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AuthResponse.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthUseCase authUseCase;

    public AuthController(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;
    }

    @Operation(summary = "Register a new tenant and admin user")
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> register(@Valid @RequestBody CreateTenantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authUseCase.register(request));
    }

    @Operation(summary = "Authenticate user credentials")
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authUseCase.authenticate(request));
    }

    @Operation(summary = "Refresh access token")
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDto> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authUseCase.refreshToken(request.refreshToken()));
    }

    @Operation(summary = "Get current authenticated user")
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me() {
        return ResponseEntity.ok(authUseCase.getCurrentUser());
    }
}
