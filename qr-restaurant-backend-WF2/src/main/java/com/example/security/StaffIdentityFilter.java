package com.example.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.security.credential.TokenCredential;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;
import io.quarkus.security.runtime.SecurityIdentityAssociation;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.HttpHeaders;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Map;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerRequestFilter;

public class StaffIdentityFilter {

    private static final Logger LOG = Logger.getLogger(StaffIdentityFilter.class);

    @Inject
    SecurityIdentityAssociation securityIdentityAssociation;
    @Inject
    ObjectMapper objectMapper;

    @ServerRequestFilter(preMatching = true)
    public void filter(ContainerRequestContext requestContext) {
        String token = extractToken(requestContext.getHeaderString(HttpHeaders.AUTHORIZATION),
                requestContext.getUriInfo().getQueryParameters().getFirst("token"),
                requestContext.getHeaderString(HttpHeaders.COOKIE));
        String role = extractRole(requestContext.getHeaderString("X-Staff-Role"),
                requestContext.getHeaderString(HttpHeaders.COOKIE));

        if (token == null || token.isBlank()) {
            LOG.info("No auth token found for request " + requestContext.getUriInfo().getPath());
            return;
        }

        if (role == null || role.isBlank()) {
            LOG.info("No role found for request " + requestContext.getUriInfo().getPath());
            return;
        }

        LOG.infof("Authenticated token with role %s for %s", role, requestContext.getUriInfo().getPath());
        Principal principal = () -> "staff";
        SecurityIdentity identity = QuarkusSecurityIdentity.builder()
                .setPrincipal(principal)
                .addCredential(new TokenCredential(token, "Bearer"))
                .addRole(role)
                .addAttribute("role", role)
                .build();

        securityIdentityAssociation.setIdentity(identity);
    }

    private String extractToken(String authHeader, String tokenParam, String cookieHeader) {
        if (authHeader != null) {
            String lower = authHeader.toLowerCase();
            if (lower.startsWith("bearer ")) {
                return authHeader.substring(7).trim();
            }
        }
        if (tokenParam != null && !tokenParam.isBlank()) {
            return tokenParam;
        }
        return extractTokenFromCookie(cookieHeader);
    }

    private String extractTokenFromCookie(String cookieHeader) {
        if (cookieHeader == null || cookieHeader.isBlank()) {
            return null;
        }
        String[] parts = cookieHeader.split(";");
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.startsWith("staff-info=")) {
                String raw = trimmed.substring("staff-info=".length());
                try {
                    Map<?, ?> json = tryParseTokenJson(raw);
                    Object token = json.get("token");
                    return token != null ? token.toString() : null;
                } catch (Exception ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private String extractRole(String roleHeader, String cookieHeader) {
        if (roleHeader != null && !roleHeader.isBlank()) {
            return roleHeader;
        }
        if (cookieHeader == null || cookieHeader.isBlank()) {
            return null;
        }
        String[] parts = cookieHeader.split(";");
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.startsWith("staff-info=")) {
                String raw = trimmed.substring("staff-info=".length());
                try {
                    Map<?, ?> json = tryParseTokenJson(raw);
                    Object role = json.get("role");
                    return role != null ? role.toString() : null;
                } catch (Exception ignored) {
                    return null;
                }
            }
        }
        return null;
    }
    private Map<?, ?> tryParseTokenJson(String raw) throws Exception {
        try {
            return objectMapper.readValue(raw, Map.class);
        } catch (Exception first) {
            String decodedOnce = URLDecoder.decode(raw, StandardCharsets.UTF_8);
            try {
                return objectMapper.readValue(decodedOnce, Map.class);
            } catch (Exception second) {
                String decodedTwice = URLDecoder.decode(decodedOnce, StandardCharsets.UTF_8);
                return objectMapper.readValue(decodedTwice, Map.class);
            }
        }
    }
}
