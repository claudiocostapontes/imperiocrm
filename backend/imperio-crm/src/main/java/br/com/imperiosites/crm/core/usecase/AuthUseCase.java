package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.Tenant;
import br.com.imperiosites.crm.core.domain.entity.User;
import br.com.imperiosites.crm.core.domain.repository.TenantRepository;
import br.com.imperiosites.crm.core.domain.repository.UserRepository;
import br.com.imperiosites.crm.core.domain.valueobject.Document;
import br.com.imperiosites.crm.infrastructure.multitenant.TenantContext;
import br.com.imperiosites.crm.infrastructure.security.jwt.JwtAuthenticationToken;
import br.com.imperiosites.crm.infrastructure.security.jwt.JwtTokenProvider;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AuthRequest.CreateTenantRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AuthRequest.LoginRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AuthResponse.AuthResponseDto;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AuthResponse.UserResponse;
import br.com.imperiosites.crm.shared.enums.DocumentType;
import br.com.imperiosites.crm.shared.enums.TenantStatus;
import br.com.imperiosites.crm.shared.enums.UserRole;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import br.com.imperiosites.crm.shared.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class AuthUseCase {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final long expirationMs;

    public AuthUseCase(
            TenantRepository tenantRepository,
            UserRepository userRepository,
            JwtTokenProvider tokenProvider,
            PasswordEncoder passwordEncoder,
            @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
        this.expirationMs = expirationMs;
    }

    public AuthResponseDto register(CreateTenantRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new UnauthorizedException("Email already registered");
        }

        String slug = generateSlug(request.name());
        int suffix = 1;
        String baseSlug = slug;
        while (tenantRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + suffix++;
        }

        Document document = null;
        if (request.document() != null && !request.document().isBlank()) {
            var cleaned = request.document().replaceAll("\\D", "");
            var type = cleaned.length() == 11 ? DocumentType.CPF : DocumentType.CNPJ;
            document = new Document(cleaned, type);
        }

        var tenant = tenantRepository.save(new Tenant(
                UUID.randomUUID(),
                request.name(),
                slug,
                document,
                request.email(),
                null,
                TenantStatus.ACTIVE,
                "TRIAL",
                LocalDateTime.now().plusDays(30),
                LocalDateTime.now(),
                LocalDateTime.now()
        ));

        var passwordHash = passwordEncoder.encode(request.password());

        var user = userRepository.save(new User(
                UUID.randomUUID(),
                tenant.id(),
                request.name(),
                request.email(),
                passwordHash,
                false,
                false,
                null,
                null,
                Set.of(UserRole.ADMIN),
                null,
                LocalDateTime.now(),
                LocalDateTime.now(),
                true
        ));

        var accessToken = tokenProvider.generateToken(
                user.email(),
                tenant.id().toString(),
                tenant.slug(),
                user.roles().stream().map(Enum::name).toList()
        );
        var refreshToken = tokenProvider.generateRefreshToken(user.email());

        return new AuthResponseDto(accessToken, refreshToken, expirationMs / 1000, "Bearer");
    }

    public AuthResponseDto authenticate(LoginRequest request) {
        var user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!user.active()) {
            throw new UnauthorizedException("Account is inactive");
        }

        if (!passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        var tenant = tenantRepository.findById(user.tenantId())
                .orElseThrow(() -> new NotFoundException("Tenant", user.tenantId()));

        var accessToken = tokenProvider.generateToken(
                user.email(),
                tenant.id().toString(),
                tenant.slug(),
                user.roles().stream().map(Enum::name).toList()
        );
        var refreshToken = tokenProvider.generateRefreshToken(user.email());

        return new AuthResponseDto(accessToken, refreshToken, expirationMs / 1000, "Bearer");
    }

    public AuthResponseDto refreshToken(String refreshToken) {
        if (!tokenProvider.validateToken(refreshToken)) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }

        Claims claims = tokenProvider.getClaims(refreshToken);
        if (!"refresh".equals(claims.get("type"))) {
            throw new UnauthorizedException("Invalid token type");
        }

        var email = claims.getSubject();
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        var tenant = tenantRepository.findById(user.tenantId())
                .orElseThrow(() -> new NotFoundException("Tenant", user.tenantId()));

        var newAccessToken = tokenProvider.generateToken(
                user.email(),
                tenant.id().toString(),
                tenant.slug(),
                user.roles().stream().map(Enum::name).toList()
        );
        var newRefreshToken = tokenProvider.generateRefreshToken(user.email());

        return new AuthResponseDto(newAccessToken, newRefreshToken, expirationMs / 1000, "Bearer");
    }

    public UserResponse getCurrentUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Not authenticated");
        }

        var principal = (String) authentication.getPrincipal();
        String tenantId;

        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            tenantId = String.valueOf(jwtAuth.getTenantId());
        } else {
            tenantId = String.valueOf(TenantContext.getTenantId());
        }

        if (tenantId == null) {
            throw new UnauthorizedException("Tenant context not found");
        }

        var user = userRepository.findByEmailAndTenantId(principal, UUID.fromString(tenantId))
                .orElseThrow(() -> new NotFoundException("User", principal));

        return new UserResponse(
                user.id(),
                user.name(),
                user.email(),
                user.roles(),
                user.tenantId(),
                user.avatarUrl()
        );
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\-]", "-")
                .replaceAll("-{2,}", "-")
                .replaceAll("^-|-$", "");
    }
}
