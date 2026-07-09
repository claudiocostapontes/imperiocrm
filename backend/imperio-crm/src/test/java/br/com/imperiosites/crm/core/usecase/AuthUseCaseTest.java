package br.com.imperiosites.crm.core.usecase;

import br.com.imperiosites.crm.core.domain.entity.Tenant;
import br.com.imperiosites.crm.core.domain.entity.User;
import br.com.imperiosites.crm.core.domain.repository.TenantRepository;
import br.com.imperiosites.crm.core.domain.repository.UserRepository;
import br.com.imperiosites.crm.core.domain.valueobject.Document;
import br.com.imperiosites.crm.infrastructure.security.jwt.JwtAuthenticationToken;
import br.com.imperiosites.crm.infrastructure.security.jwt.JwtTokenProvider;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AuthRequest.CreateTenantRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.request.AuthRequest.LoginRequest;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AuthResponse.AuthResponseDto;
import br.com.imperiosites.crm.infrastructure.web.dto.response.AuthResponse.UserResponse;
import br.com.imperiosites.crm.shared.enums.TenantStatus;
import br.com.imperiosites.crm.shared.enums.UserRole;
import br.com.imperiosites.crm.shared.exception.NotFoundException;
import br.com.imperiosites.crm.shared.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class AuthUseCaseTest {

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthUseCase authUseCase;

    @Captor
    private ArgumentCaptor<Tenant> tenantCaptor;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    private static final UUID TENANT_ID = UUID.randomUUID();
    private static final UUID USER_ID = UUID.randomUUID();
    private static final String EMAIL = "admin@imperio.com.br";
    private static final String PASSWORD = "Str0ng!Pass";
    private static final String HASH = "$2a$10$encryptedhash";
    private static final String ACCESS_TOKEN = "eyJhbGciOiJIUzI1NiIs...";
    private static final String REFRESH_TOKEN = "eyJhbGciOiJIUzI1NiIs.refresh...";

    @Test
    void register_shouldCreateTenantAndUserAndReturnToken() {
        var request = new CreateTenantRequest("Império Sites", EMAIL, PASSWORD, "Império Sites Ltda", "12.345.678/0001-90");

        given(userRepository.existsByEmail(EMAIL)).willReturn(false);
        given(tenantRepository.existsBySlug(anyString())).willReturn(false);
        given(tenantRepository.save(any(Tenant.class))).willAnswer(i -> i.getArgument(0));
        given(passwordEncoder.encode(PASSWORD)).willReturn(HASH);
        given(userRepository.save(any(User.class))).willAnswer(i -> i.getArgument(0));
        given(tokenProvider.generateToken(anyString(), anyString(), anyString(), anyList()))
                .willReturn(ACCESS_TOKEN);
        given(tokenProvider.generateRefreshToken(EMAIL)).willReturn(REFRESH_TOKEN);

        var result = authUseCase.register(request);

        assertThat(result.accessToken()).isEqualTo(ACCESS_TOKEN);
        assertThat(result.refreshToken()).isEqualTo(REFRESH_TOKEN);
        assertThat(result.expiresIn()).isPositive();
        assertThat(result.tokenType()).isEqualTo("Bearer");

        then(tenantRepository).should(times(1)).save(tenantCaptor.capture());
        var savedTenant = tenantCaptor.getValue();
        assertThat(savedTenant.name()).isEqualTo("Império Sites");
        assertThat(savedTenant.email()).isEqualTo(EMAIL);
        assertThat(savedTenant.status()).isEqualTo(TenantStatus.ACTIVE);

        then(userRepository).should(times(1)).save(userCaptor.capture());
        var savedUser = userCaptor.getValue();
        assertThat(savedUser.email()).isEqualTo(EMAIL);
        assertThat(savedUser.passwordHash()).isEqualTo(HASH);
        assertThat(savedUser.roles()).contains(UserRole.ADMIN);
        assertThat(savedUser.active()).isTrue();
    }

    @Test
    void register_shouldThrowWhenEmailExists() {
        var request = new CreateTenantRequest("Império Sites", EMAIL, PASSWORD, "Império Sites Ltda", null);

        given(userRepository.existsByEmail(EMAIL)).willReturn(true);

        assertThatThrownBy(() -> authUseCase.register(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Email already registered");

        then(tenantRepository).should(never()).save(any());
        then(userRepository).should(never()).save(any());
    }

    @Test
    void authenticate_shouldReturnTokenWhenCredentialsValid() {
        var request = new LoginRequest(EMAIL, PASSWORD);
        var user = new User(USER_ID, TENANT_ID, "Admin", EMAIL, HASH,
                false, false, null, null, Set.of(UserRole.ADMIN),
                null, LocalDateTime.now(), LocalDateTime.now(), true);
        var tenant = new Tenant(TENANT_ID, "Império Sites", "imperio-sites", null,
                EMAIL, null, TenantStatus.ACTIVE, "TRIAL",
                LocalDateTime.now().plusDays(30), LocalDateTime.now(), LocalDateTime.now());

        given(userRepository.findByEmail(EMAIL)).willReturn(Optional.of(user));
        given(passwordEncoder.matches(PASSWORD, HASH)).willReturn(true);
        given(tenantRepository.findById(TENANT_ID)).willReturn(Optional.of(tenant));
        given(tokenProvider.generateToken(EMAIL, TENANT_ID.toString(), tenant.slug(), anyList()))
                .willReturn(ACCESS_TOKEN);
        given(tokenProvider.generateRefreshToken(EMAIL)).willReturn(REFRESH_TOKEN);

        var result = authUseCase.authenticate(request);

        assertThat(result.accessToken()).isEqualTo(ACCESS_TOKEN);
        assertThat(result.refreshToken()).isEqualTo(REFRESH_TOKEN);
    }

    @Test
    void authenticate_shouldThrowWhenEmailNotFound() {
        var request = new LoginRequest(EMAIL, PASSWORD);

        given(userRepository.findByEmail(EMAIL)).willReturn(Optional.empty());

        assertThatThrownBy(() -> authUseCase.authenticate(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Invalid email or password");
    }

    @Test
    void authenticate_shouldThrowWhenPasswordInvalid() {
        var request = new LoginRequest(EMAIL, "wrong-password");
        var user = new User(USER_ID, TENANT_ID, "Admin", EMAIL, HASH,
                false, false, null, null, Set.of(UserRole.ADMIN),
                null, LocalDateTime.now(), LocalDateTime.now(), true);

        given(userRepository.findByEmail(EMAIL)).willReturn(Optional.of(user));
        given(passwordEncoder.matches("wrong-password", HASH)).willReturn(false);

        assertThatThrownBy(() -> authUseCase.authenticate(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Invalid email or password");
    }

    @Test
    void authenticate_shouldThrowWhenAccountInactive() {
        var request = new LoginRequest(EMAIL, PASSWORD);
        var user = new User(USER_ID, TENANT_ID, "Admin", EMAIL, HASH,
                false, false, null, null, Set.of(UserRole.ADMIN),
                null, LocalDateTime.now(), LocalDateTime.now(), false);

        given(userRepository.findByEmail(EMAIL)).willReturn(Optional.of(user));

        assertThatThrownBy(() -> authUseCase.authenticate(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Account is inactive");
    }

    @Test
    void refreshToken_shouldReturnNewTokensWhenValid() {
        var claims = mock(Claims.class);
        var user = new User(USER_ID, TENANT_ID, "Admin", EMAIL, HASH,
                false, false, null, null, Set.of(UserRole.ADMIN),
                null, LocalDateTime.now(), LocalDateTime.now(), true);
        var tenant = new Tenant(TENANT_ID, "Império Sites", "imperio-sites", null,
                EMAIL, null, TenantStatus.ACTIVE, "TRIAL",
                LocalDateTime.now().plusDays(30), LocalDateTime.now(), LocalDateTime.now());

        given(tokenProvider.validateToken(REFRESH_TOKEN)).willReturn(true);
        given(tokenProvider.getClaims(REFRESH_TOKEN)).willReturn(claims);
        given(claims.get("type")).willReturn("refresh");
        given(claims.getSubject()).willReturn(EMAIL);
        given(userRepository.findByEmail(EMAIL)).willReturn(Optional.of(user));
        given(tenantRepository.findById(TENANT_ID)).willReturn(Optional.of(tenant));
        given(tokenProvider.generateToken(EMAIL, TENANT_ID.toString(), tenant.slug(), anyList()))
                .willReturn("new-access-token");
        given(tokenProvider.generateRefreshToken(EMAIL)).willReturn("new-refresh-token");

        var result = authUseCase.refreshToken(REFRESH_TOKEN);

        assertThat(result.accessToken()).isEqualTo("new-access-token");
        assertThat(result.refreshToken()).isEqualTo("new-refresh-token");
    }

    @Test
    void refreshToken_shouldThrowWhenExpired() {
        given(tokenProvider.validateToken(REFRESH_TOKEN)).willReturn(false);

        assertThatThrownBy(() -> authUseCase.refreshToken(REFRESH_TOKEN))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Invalid or expired refresh token");
    }

    @Test
    void getCurrentUser_shouldReturnUserResponse() {
        var authentication = mock(JwtAuthenticationToken.class);
        var securityContext = mock(SecurityContext.class);
        var user = new User(USER_ID, TENANT_ID, "Admin", EMAIL, HASH,
                false, false, null, "https://avatar.url", Set.of(UserRole.ADMIN),
                null, LocalDateTime.now(), LocalDateTime.now(), true);

        given(securityContext.getAuthentication()).willReturn(authentication);
        given(authentication.isAuthenticated()).willReturn(true);
        given(authentication.getPrincipal()).willReturn(EMAIL);
        given(authentication.getTenantId()).willReturn(TENANT_ID);
        given(userRepository.findByEmailAndTenantId(EMAIL, TENANT_ID)).willReturn(Optional.of(user));

        try (var mockedSecurityContext = mockStatic(SecurityContextHolder.class)) {
            mockedSecurityContext.when(SecurityContextHolder::getContext).thenReturn(securityContext);

            var result = authUseCase.getCurrentUser();

            assertThat(result.id()).isEqualTo(USER_ID);
            assertThat(result.name()).isEqualTo("Admin");
            assertThat(result.email()).isEqualTo(EMAIL);
            assertThat(result.roles()).contains(UserRole.ADMIN);
            assertThat(result.tenantId()).isEqualTo(TENANT_ID);
            assertThat(result.avatarUrl()).isEqualTo("https://avatar.url");
        }
    }
}
