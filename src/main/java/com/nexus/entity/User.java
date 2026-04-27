package com.nexus.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entity: users
 * Stores Google OAuth2 identity + tokens (the "Master Key").
 * The access_token is kept server-side ONLY — never in a cookie.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "google_id", unique = true, nullable = false, length = 64)
    private String googleId;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(name = "display_name", length = 128)
    private String displayName;

    @Column(name = "avatar_url", length = 512)
    private String avatarUrl;

    /** OAuth2 Bearer token — persisted server-side, never in browser cookie */
    @Column(name = "access_token", columnDefinition = "TEXT")
    private String accessToken;

    /** Refresh token to silently renew the access token */
    @Column(name = "refresh_token", columnDefinition = "TEXT")
    private String refreshToken;

    /** Token expiry for proactive renewal checks */
    @Column(name = "token_expires_at")
    private LocalDateTime tokenExpiresAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ─── Manual Getters/Setters ───────────────────────────────────────────

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGoogleId() {
        return googleId;
    }

    public void setGoogleId(String googleId) {
        this.googleId = googleId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public LocalDateTime getTokenExpiresAt() {
        return tokenExpiresAt;
    }

    public void setTokenExpiresAt(LocalDateTime tokenExpiresAt) {
        this.tokenExpiresAt = tokenExpiresAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // ─── Manual Builder Pattern ──────────────────────────────────────────

    public User() {
    }

    public static UserBuilder builder() {
        return new UserBuilder();
    }

    public static class UserBuilder {
        private final User user = new User();

        public UserBuilder googleId(String val) {
            user.setGoogleId(val);
            return this;
        }

        public UserBuilder email(String val) {
            user.setEmail(val);
            return this;
        }

        public UserBuilder displayName(String val) {
            user.setDisplayName(val);
            return this;
        }

        public UserBuilder avatarUrl(String val) {
            user.setAvatarUrl(val);
            return this;
        }

        public UserBuilder accessToken(String val) {
            user.setAccessToken(val);
            return this;
        }

        public UserBuilder refreshToken(String val) {
            user.setRefreshToken(val);
            return this;
        }

        public UserBuilder tokenExpiresAt(LocalDateTime val) {
            user.setTokenExpiresAt(val);
            return this;
        }

        public User build() {
            return user;
        }
    }
}
