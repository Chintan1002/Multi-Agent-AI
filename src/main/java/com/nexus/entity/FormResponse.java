package com.nexus.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entity: form_responses
 * Records every webhook-delivered form submission and tracks Smart Reply
 * status.
 */
@Entity
@Table(name = "form_responses")
public class FormResponse {

    public enum AiClassification {
        SUPPORT_REQUEST, DATA_SUBMISSION, GENERAL_QUERY, SPAM
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_id_ref", nullable = false)
    private GoogleForm form;

    @Column(name = "respondent_email", length = 255)
    private String respondentEmail;

    @Column(name = "response_text", columnDefinition = "TEXT")
    private String responseText;

    @Enumerated(EnumType.STRING)
    @Column(name = "ai_classification", length = 32)
    private AiClassification aiClassification;

    @Column(name = "ai_draft_reply", columnDefinition = "TEXT")
    private String aiDraftReply;

    @Column(name = "ai_response_sent", nullable = false)
    private boolean aiResponseSent = false;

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

    public GoogleForm getForm() {
        return form;
    }

    public void setForm(GoogleForm form) {
        this.form = form;
    }

    public String getRespondentEmail() {
        return respondentEmail;
    }

    public void setRespondentEmail(String respondentEmail) {
        this.respondentEmail = respondentEmail;
    }

    public String getResponseText() {
        return responseText;
    }

    public void setResponseText(String responseText) {
        this.responseText = responseText;
    }

    public AiClassification getAiClassification() {
        return aiClassification;
    }

    public void setAiClassification(AiClassification aiClassification) {
        this.aiClassification = aiClassification;
    }

    public String getAiDraftReply() {
        return aiDraftReply;
    }

    public void setAiDraftReply(String aiDraftReply) {
        this.aiDraftReply = aiDraftReply;
    }

    public boolean isAiResponseSent() {
        return aiResponseSent;
    }

    public void setAiResponseSent(boolean aiResponseSent) {
        this.aiResponseSent = aiResponseSent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // ─── Manual Builder ──────────────────────────────────────────────────

    public FormResponse() {
    }

    public static FormResponseBuilder builder() {
        return new FormResponseBuilder();
    }

    public static class FormResponseBuilder {
        private final FormResponse instance = new FormResponse();

        public FormResponseBuilder form(GoogleForm val) {
            instance.setForm(val);
            return this;
        }

        public FormResponseBuilder respondentEmail(String val) {
            instance.setRespondentEmail(val);
            return this;
        }

        public FormResponseBuilder responseText(String val) {
            instance.setResponseText(val);
            return this;
        }

        public FormResponseBuilder aiClassification(AiClassification val) {
            instance.setAiClassification(val);
            return this;
        }

        public FormResponseBuilder aiDraftReply(String val) {
            instance.setAiDraftReply(val);
            return this;
        }

        public FormResponseBuilder aiResponseSent(boolean val) {
            instance.setAiResponseSent(val);
            return this;
        }

        public FormResponse build() {
            return instance;
        }
    }
}
