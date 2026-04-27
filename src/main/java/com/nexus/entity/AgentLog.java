package com.nexus.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entity: agent_logs
 * Immutable record of every AI invocation — image prompts, video scripts, etc.
 */
@Entity
@Table(name = "agent_logs", indexes = {
        @Index(name = "idx_agent_user", columnList = "user_id"),
        @Index(name = "idx_agent_type", columnList = "agent_type")
})
public class AgentLog {

    public enum AgentType {
        IMAGE_ARCHITECT, CINEMA_PRODUCER, SMART_AUTOMATOR
    }

    public enum Status {
        PENDING, SUCCESS, FAILED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "agent_type", nullable = false, length = 32)
    private AgentType agentType;

    @Column(name = "raw_prompt", columnDefinition = "TEXT")
    private String rawPrompt;

    @Column(name = "refined_prompt", columnDefinition = "TEXT")
    private String refinedPrompt;

    @Column(name = "asset_url", columnDefinition = "TEXT")
    private String assetUrl;

    @Column(name = "raw_response", columnDefinition = "TEXT")
    private String rawResponse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status = Status.PENDING;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ─── Manual Getters/Setters ───────────────────────────────────────────

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public AgentType getAgentType() {
        return agentType;
    }

    public void setAgentType(AgentType agentType) {
        this.agentType = agentType;
    }

    public String getRawPrompt() {
        return rawPrompt;
    }

    public void setRawPrompt(String rawPrompt) {
        this.rawPrompt = rawPrompt;
    }

    public String getRefinedPrompt() {
        return refinedPrompt;
    }

    public void setRefinedPrompt(String refinedPrompt) {
        this.refinedPrompt = refinedPrompt;
    }

    public String getAssetUrl() {
        return assetUrl;
    }

    public void setAssetUrl(String assetUrl) {
        this.assetUrl = assetUrl;
    }

    public String getRawResponse() {
        return rawResponse;
    }

    public void setRawResponse(String rawResponse) {
        this.rawResponse = rawResponse;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // ─── Manual Builder ──────────────────────────────────────────────────

    public AgentLog() {
    }

    public static AgentLogBuilder builder() {
        return new AgentLogBuilder();
    }

    public static class AgentLogBuilder {
        private final AgentLog log = new AgentLog();

        public AgentLogBuilder user(User val) {
            log.setUser(val);
            return this;
        }

        public AgentLogBuilder agentType(AgentType val) {
            log.setAgentType(val);
            return this;
        }

        public AgentLogBuilder rawPrompt(String val) {
            log.setRawPrompt(val);
            return this;
        }

        public AgentLogBuilder refinedPrompt(String val) {
            log.setRefinedPrompt(val);
            return this;
        }

        public AgentLogBuilder assetUrl(String val) {
            log.setAssetUrl(val);
            return this;
        }

        public AgentLogBuilder status(Status val) {
            log.setStatus(val);
            return this;
        }

        public AgentLog build() {
            return log;
        }
    }
}
