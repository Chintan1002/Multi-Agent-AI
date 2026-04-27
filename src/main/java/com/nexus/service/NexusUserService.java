package com.nexus.service;

import com.nexus.entity.User;
import com.nexus.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * NexusUserService — User Identity & Token Persistence
 */
@Service
public class NexusUserService extends OidcUserService {

    private static final Logger log = LoggerFactory.getLogger(NexusUserService.class);

    private final UserRepository userRepository;
    private final OAuth2AuthorizedClientService authorizedClientService;

    public NexusUserService(UserRepository userRepository, OAuth2AuthorizedClientService authorizedClientService) {
        this.userRepository = userRepository;
        this.authorizedClientService = authorizedClientService;
    }

    @Override
    @Transactional
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);

        try {
            String googleId = oidcUser.getSubject();
            Optional<User> existing = userRepository.findByGoogleId(googleId);

            if (existing.isEmpty()) {
                User newUser = User.builder()
                        .googleId(googleId)
                        .email(oidcUser.getEmail())
                        .displayName(oidcUser.getFullName())
                        .avatarUrl(oidcUser.getPicture())
                        .build();
                userRepository.saveAndFlush(newUser);
                log.info("[NexusUser] New user registered: {}", oidcUser.getEmail());
            } else {
                User u = existing.get();
                u.setDisplayName(oidcUser.getFullName());
                u.setAvatarUrl(oidcUser.getPicture());
                userRepository.saveAndFlush(u);
            }
        } catch (Exception e) {
            log.error("[NexusUser] CRITICAL: Failed to save user during login: {}", e.getMessage());
            throw new OAuth2AuthenticationException("Database persistence failed during login");
        }

        return oidcUser;
    }

    public User getOrCreateUser(OidcUser oidcUser) {
        String googleId = oidcUser.getSubject();
        return userRepository.findByGoogleId(googleId)
                .orElseGet(() -> {
                    log.warn("[Dashboard] User not in DB yet, creating stub for: {}", oidcUser.getEmail());
                    User newUser = User.builder()
                            .googleId(googleId)
                            .email(oidcUser.getEmail())
                            .displayName(oidcUser.getFullName())
                            .avatarUrl(oidcUser.getPicture())
                            .build();
                    return userRepository.saveAndFlush(newUser);
                });
    }

    @Transactional
    public void upsertUser(OidcUser oidcUser, String accessToken, String refreshToken, LocalDateTime expiresAt) {
        String googleId = oidcUser.getSubject();
        Optional<User> existing = userRepository.findByGoogleId(googleId);

        if (existing.isPresent()) {
            userRepository.updateTokens(googleId, accessToken, refreshToken, expiresAt);
        } else {
            User newUser = User.builder()
                    .googleId(googleId)
                    .email(oidcUser.getEmail())
                    .displayName(oidcUser.getFullName())
                    .avatarUrl(oidcUser.getPicture())
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenExpiresAt(expiresAt)
                    .build();
            userRepository.save(newUser);
        }
        log.info("[NexusUser] Tokens persisted for: {}", oidcUser.getEmail());
    }

    public OAuth2AuthorizedClient loadAuthorizedClient(OAuth2AuthenticationToken token) {
        return authorizedClientService.loadAuthorizedClient(
                token.getAuthorizedClientRegistrationId(),
                token.getName());
    }

    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByGoogleId(String googleId) {
        return userRepository.findByGoogleId(googleId);
    }
}
