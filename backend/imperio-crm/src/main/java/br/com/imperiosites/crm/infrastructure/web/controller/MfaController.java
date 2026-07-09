package br.com.imperiosites.crm.infrastructure.web.controller;

import br.com.imperiosites.crm.infrastructure.persistence.repository.UserJpaRepository;
import br.com.imperiosites.crm.infrastructure.security.jwt.JwtAuthenticationToken;
import br.com.imperiosites.crm.infrastructure.security.mfa.MfaService;
import br.com.imperiosites.crm.shared.exception.UnauthorizedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "MFA")
@RestController
@RequestMapping("/api/auth/mfa")
@PreAuthorize("isAuthenticated()")
public class MfaController {

    private final MfaService mfaService;
    private final UserJpaRepository userRepository;

    public MfaController(MfaService mfaService, UserJpaRepository userRepository) {
        this.mfaService = mfaService;
        this.userRepository = userRepository;
    }

    @Operation(summary = "Setup MFA - generates secret and QR code URL")
    @PostMapping("/setup")
    public ResponseEntity<Map<String, String>> setup() {
        String email = getCurrentUserEmail();
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        String qrCodeUrl = mfaService.setupMfa(user.getId());
        return ResponseEntity.ok(Map.of(
                "qrCodeUrl", qrCodeUrl,
                "message", "Scan the QR code with your authenticator app, then call /verify"
        ));
    }

    @Operation(summary = "Verify code and enable MFA")
    @PostMapping("/verify")
    public ResponseEntity<Map<String, String>> verify(@RequestBody VerifyCodeRequest request) {
        String email = getCurrentUserEmail();
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        mfaService.enableMfa(user.getId(), request.code());
        return ResponseEntity.ok(Map.of(
                "message", "MFA enabled successfully"
        ));
    }

    @Operation(summary = "Disable MFA")
    @PostMapping("/disable")
    public ResponseEntity<Map<String, String>> disable() {
        String email = getCurrentUserEmail();
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        mfaService.disableMfa(user.getId());
        return ResponseEntity.ok(Map.of(
                "message", "MFA disabled successfully"
        ));
    }

    @Operation(summary = "Validate MFA code during login (two-step verification)")
    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validate(@RequestBody VerifyCodeRequest request) {
        String email = getCurrentUserEmail();
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        boolean valid = mfaService.validateLoginCode(user.getId(), request.code());
        return ResponseEntity.ok(Map.of(
                "valid", valid,
                "message", valid ? "Code verified" : "Invalid code"
        ));
    }

    private String getCurrentUserEmail() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Not authenticated");
        }

        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            return (String) jwtAuth.getPrincipal();
        }

        var principal = authentication.getPrincipal();
        if (principal instanceof String email) {
            return email;
        }

        throw new UnauthorizedException("Unable to get user from authentication context");
    }

    public record VerifyCodeRequest(
            @Min(0) @Max(999999) int code
    ) {}
}
