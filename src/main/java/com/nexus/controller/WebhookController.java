package com.nexus.controller;

import com.nexus.service.agents.AutomationAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * WebhookController
 * Accessible without authentication (secured via CSRF bypass in
 * SecurityConfig).
 * Listens for POST requests from Google Forms (via Apps Script).
 */
@RestController
@RequestMapping("/api/webhook")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final AutomationAgent automationAgent;

    public WebhookController(AutomationAgent automationAgent) {
        this.automationAgent = automationAgent;
    }

    /**
     * Entry point for Google Form submissions.
     * Expects: { "formId": "...", "respondentEmail": "...", "responseText": "..." }
     */
    @PostMapping("/forms")
    public ResponseEntity<String> handleFormSubmission(@RequestBody Map<String, String> payload) {
        String formId = payload.get("formId");
        String email = payload.get("respondentEmail");
        String text = payload.get("responseText");

        if (formId == null || text == null) {
            log.warn("[Webhook] Invalid payload received: {}", payload);
            return ResponseEntity.badRequest().body("Missing formId or responseText");
        }

        log.info("[Webhook] Received submission for form: {}", formId);

        try {
            // Process async/through virtual threads via the agent
            automationAgent.processWebhookResponse(formId, email, text);
            return ResponseEntity.ok("Submission processed");
        } catch (Exception e) {
            log.error("[Webhook] Processing failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body("Error processing submission");
        }
    }
}
