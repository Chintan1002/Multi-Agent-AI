package com.nexus.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity: google_forms
 * Tracks every Google Form created by Agent C.
 */
@Entity
@Table(name = "google_forms")
public class GoogleForm {

    public enum FormStatus {
        ACTIVE, PAUSED, ARCHIVED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "form_id", unique = true, nullable = false, length = 128)
    private String formId;

    @Column(name = "form_title", nullable = false, length = 256)
    private String formTitle;

    @Column(name = "form_url", columnDefinition = "TEXT")
    private String formUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private FormStatus status = FormStatus.ACTIVE;

    @Column(name = "questions_json", columnDefinition = "TEXT")
    private String questionsJson;

    @OneToMany(mappedBy = "form", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<FormResponse> responses;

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

    public String getFormId() {
        return formId;
    }

    public void setFormId(String formId) {
        this.formId = formId;
    }

    public String getFormTitle() {
        return formTitle;
    }

    public void setFormTitle(String formTitle) {
        this.formTitle = formTitle;
    }

    public String getFormUrl() {
        return formUrl;
    }

    public void setFormUrl(String formUrl) {
        this.formUrl = formUrl;
    }

    public FormStatus getStatus() {
        return status;
    }

    public void setStatus(FormStatus status) {
        this.status = status;
    }

    public String getQuestionsJson() {
        return questionsJson;
    }

    public void setQuestionsJson(String questionsJson) {
        this.questionsJson = questionsJson;
    }

    public List<FormResponse> getResponses() {
        return responses;
    }

    public void setResponses(List<FormResponse> responses) {
        this.responses = responses;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // ─── Manual Builder ──────────────────────────────────────────────────

    public GoogleForm() {
    }

    public static GoogleFormBuilder builder() {
        return new GoogleFormBuilder();
    }

    public static class GoogleFormBuilder {
        private final GoogleForm instance = new GoogleForm();

        public GoogleFormBuilder user(User val) {
            instance.setUser(val);
            return this;
        }

        public GoogleFormBuilder formId(String val) {
            instance.setFormId(val);
            return this;
        }

        public GoogleFormBuilder formTitle(String val) {
            instance.setFormTitle(val);
            return this;
        }

        public GoogleFormBuilder formUrl(String val) {
            instance.setFormUrl(val);
            return this;
        }

        public GoogleFormBuilder status(FormStatus val) {
            instance.setStatus(val);
            return this;
        }

        public GoogleFormBuilder questionsJson(String val) {
            instance.setQuestionsJson(val);
            return this;
        }

        public GoogleForm build() {
            return instance;
        }
    }
}
