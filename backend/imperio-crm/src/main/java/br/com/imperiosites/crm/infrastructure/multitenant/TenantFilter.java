package br.com.imperiosites.crm.infrastructure.multitenant;

import br.com.imperiosites.crm.infrastructure.security.jwt.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TenantFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    public TenantFilter(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {
        try {
            extractTenantFromToken(request);
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private void extractTenantFromToken(HttpServletRequest request) {
        var authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            var token = authHeader.substring(7);
            if (jwtTokenProvider.validateToken(token)) {
                var claims = jwtTokenProvider.getClaims(token);
                var tenantId = claims.get("tenant_id", String.class);
                var tenantSlug = claims.get("tenant_slug", String.class);
                if (tenantId != null) {
                    TenantContext.setTenantId(UUID.fromString(tenantId));
                }
                if (tenantSlug != null) {
                    TenantContext.setTenantSlug(tenantSlug);
                }
            }
        }
    }
}
