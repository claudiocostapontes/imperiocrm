package br.com.imperiosites.crm.infrastructure.security.jwt;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.UUID;

public class JwtAuthenticationToken extends AbstractAuthenticationToken {

    private final Object principal;
    private final UUID tenantId;
    private final String tenantSlug;

    public JwtAuthenticationToken(
            Object principal,
            UUID tenantId,
            String tenantSlug,
            Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        this.tenantId = tenantId;
        this.tenantSlug = tenantSlug;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getTenantSlug() {
        return tenantSlug;
    }
}
