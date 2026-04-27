package com.nexus.config;

import com.nexus.service.NexusUserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Objects;

/**
 * NexusAuthSuccessHandler (Master Key)
 * Intercepts successful login to persist Tokens to PostgreSQL.
 */
public class NexusAuthSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(NexusAuthSuccessHandler.class);

    private final NexusUserService nexusUserService;

    public NexusAuthSuccessHandler(NexusUserService nexusUserService) {
        this.nexusUserService = nexusUserService;
        // This is the single source of truth for the redirect
        setDefaultTargetUrl("/dashboard");
        setAlwaysUseDefaultTargetUrl(true);
    }

    public static final String SESSION_ACCESS_TOKEN_KEY = "nexus_access_token";
    public static final String SESSION_USER_EMAIL_KEY = "nexus_user_email";

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        log.info("[MasterKey] Intercepting successful login for redirect control...");

        OAuth2AuthenticationToken authToken = (OAuth2AuthenticationToken) authentication;
        OidcUser oidcUser = (OidcUser) authToken.getPrincipal();

        OAuth2AuthorizedClient client = nexusUserService.loadAuthorizedClient(authToken);

        if (client != null) {
            String accessToken = client.getAccessToken().getTokenValue();
            String refreshToken = (client.getRefreshToken() != null) ? client.getRefreshToken().getTokenValue() : null;

            LocalDateTime expiresAt = LocalDateTime.ofInstant(
                    Objects.requireNonNull(client.getAccessToken().getExpiresAt()),
                    ZoneId.systemDefault());

            // 1. Persist "Master Key" to PostgreSQL
            nexusUserService.upsertUser(oidcUser, accessToken, refreshToken, expiresAt);

            // 2. Cache in server-side session
            request.getSession().setAttribute(SESSION_ACCESS_TOKEN_KEY, accessToken);
            request.getSession().setAttribute(SESSION_USER_EMAIL_KEY, oidcUser.getEmail());

            log.info("[MasterKey] User {} tokens persisted. Redirecting to /dashboard", oidcUser.getEmail());
        } else {
            log.warn("[MasterKey] OAuth2AuthorizedClient was null for user: {}", oidcUser.getEmail());
        }

        // Use the configured default target url (/dashboard)
        super.onAuthenticationSuccess(request, response, authentication);
    }
}
