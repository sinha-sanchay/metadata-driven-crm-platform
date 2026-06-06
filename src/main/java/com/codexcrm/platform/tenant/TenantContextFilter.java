package com.codexcrm.platform.tenant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TenantContextFilter extends OncePerRequestFilter {
    private final String tenantHeader;

    public TenantContextFilter(@Value("${crm.security.tenant-header:X-Tenant-Id}") String tenantHeader) {
        this.tenantHeader = tenantHeader;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        try {
            String tenant = request.getHeader(tenantHeader);
            if (tenant != null && !tenant.isBlank()) {
                TenantContext.setTenantId(UUID.fromString(tenant));
            } else if (request.getUserPrincipal() instanceof JwtAuthenticationToken token) {
                Jwt jwt = token.getToken();
                String claim = jwt.getClaimAsString("tenant_id");
                if (claim != null) {
                    TenantContext.setTenantId(UUID.fromString(claim));
                }
            }
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
