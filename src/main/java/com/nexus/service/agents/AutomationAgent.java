package com.nexus.service.agents;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.entity.FormResponse;
import com.nexus.entity.GoogleForm;
import com.nexus.entity.User;
import com.nexus.repository.FormResponseRepository;
import com.nexus.repository.GoogleFormRepository;
import com.nexus.repository.UserRepository;
import com.nexus.service.AiReasoningService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

/**
 * AutomationAgent — Agent C: The Smart Form Automator
 */
@Service
public class AutomationAgent {

    private static final Logger log = LoggerFactory.getLogger(AutomationAgent.class);

    private final GoogleFormRepository formRepository;
    private final FormResponseRepository responseRepository;
    private final UserRepository userRepository;
    private final AiReasoningService aiReasoningService;
    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

    @Value("${google.forms.api-url}")
    private String formsApiUrl;

    @Value("${google.gmail.api-url}")
    private String gmailApiUrl;

    public AutomationAgent(GoogleFormRepository formRepository,
            FormResponseRepository responseRepository,
            UserRepository userRepository,
            AiReasoningService aiReasoningService,
            WebClient.Builder webClientBuilder,
            ObjectMapper objectMapper) {
        this.formRepository = formRepository;
        this.responseRepository = responseRepository;
        this.userRepository = userRepository;
        this.aiReasoningService = aiReasoningService;
        this.webClientBuilder = webClientBuilder;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public GoogleForm createForm(User user, String formTitle, List<Map<String, String>> formFields) {
        log.info("[AutomationAgent] Architectural Build: '{}' for user: {}", formTitle, user.getEmail());

        String accessToken = userRepository.findByGoogleId(user.getGoogleId())
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getAccessToken();

        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalStateException("Access Token Expired. Please re-login.");
        }

        // 1. Create the container
        Map<String, Object> formBody = Map.of(
                "info", Map.of(
                        "title", formTitle,
                        "documentTitle", formTitle));

        String createResponse = webClientBuilder
                .baseUrl(formsApiUrl)
                .build()
                .post()
                .uri("/forms")
                .header("Authorization", "Bearer " + accessToken)
                .header("Content-Type", "application/json")
                .bodyValue(formBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        Map<String, String> parsed = parseFormCreationResponse(createResponse, formTitle);
        String formId = parsed.get("formId");
        String formUrl = parsed.get("formUrl");

        // 2. Add structured questions
        if (!formFields.isEmpty()) {
            addQuestionsToForm(formId, accessToken, formFields);
        }

        GoogleForm googleForm = GoogleForm.builder()
                .user(user)
                .formId(formId)
                .formTitle(formTitle)
                .formUrl(formUrl)
                .status(GoogleForm.FormStatus.ACTIVE)
                .questionsJson(objectMapper.valueToTree(formFields).toString())
                .build();

        return formRepository.save(googleForm);
    }

    private void addQuestionsToForm(String formId, String accessToken, List<Map<String, String>> fields) {
        List<Map<String, Object>> requests = new ArrayList<>();
        int index = 0;

        for (Map<String, String> field : fields) {
            String title = field.getOrDefault("name", "Untitled Question");
            String type = field.getOrDefault("type", "TEXT"); // TEXT, PARAGRAPH

            Map<String, Object> questionBody = new HashMap<>();

            if ("PARAGRAPH".equalsIgnoreCase(type)) {
                questionBody.put("textQuestion", Map.of("paragraph", true));
            } else {
                questionBody.put("textQuestion", Map.of("paragraph", false));
            }

            requests.add(Map.of(
                    "createItem", Map.of(
                            "item", Map.of(
                                    "title", title,
                                    "questionItem", Map.of("question", questionBody)),
                            "location", Map.of("index", index++))));
        }

        Map<String, Object> batchBody = Map.of("requests", requests);

        webClientBuilder.baseUrl(formsApiUrl).build()
                .post()
                .uri("/forms/" + formId + ":batchUpdate")
                .header("Authorization", "Bearer " + accessToken)
                .header("Content-Type", "application/json")
                .bodyValue(batchBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    @Transactional
    public FormResponse processWebhookResponse(String googleFormId, String respondentEmail, String responseText) {
        GoogleForm form = formRepository.findByFormId(googleFormId)
                .orElseThrow(() -> new RuntimeException("Unknown form path: " + googleFormId));

        String classificationJson = aiReasoningService.classifyFormResponse(responseText);
        Map<String, Object> classification = parseClassification(classificationJson);

        FormResponse.AiClassification intent = FormResponse.AiClassification.valueOf(
                (String) classification.getOrDefault("classification", "DATA_SUBMISSION"));
        String draftReply = (String) classification.get("draft_reply");

        FormResponse response = FormResponse.builder()
                .form(form)
                .respondentEmail(respondentEmail)
                .responseText(responseText)
                .aiClassification(intent)
                .aiDraftReply(draftReply)
                .aiResponseSent(false)
                .build();
        FormResponse saved = responseRepository.save(response);

        if ((intent == FormResponse.AiClassification.SUPPORT_REQUEST ||
                intent == FormResponse.AiClassification.GENERAL_QUERY)
                && draftReply != null && !respondentEmail.isBlank()) {
            sendSmartReply(form.getUser(), respondentEmail, draftReply, form.getFormTitle(), saved);
        }
        return saved;
    }

    @Transactional
    public void sendSmartReply(User user, String toEmail, String replyBody, String formTitle,
            FormResponse responseRecord) {
        String accessToken = userRepository.findByGoogleId(user.getGoogleId())
                .orElseThrow(() -> new RuntimeException("Nexus Identity lost"))
                .getAccessToken();

        String emailRaw = buildRawEmail(user.getEmail(), toEmail, "Re: " + formTitle, replyBody);
        Map<String, String> gmailBody = Map.of("raw", emailRaw);

        try {
            webClientBuilder.baseUrl(gmailApiUrl).build()
                    .post().uri("/users/me/messages/send")
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", "application/json")
                    .bodyValue(gmailBody).retrieve().bodyToMono(String.class).block();

            responseRecord.setAiResponseSent(true);
            responseRepository.save(responseRecord);
        } catch (Exception e) {
            log.error("[AutomationAgent] Gmail link broken: {}", e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<GoogleForm> getUserForms(User user) {
        return formRepository.findByUserOrderByCreatedAtDesc(user);
    }

    private Map<String, String> parseFormCreationResponse(String json, String fallbackTitle) {
        try {
            JsonNode root = objectMapper.readTree(json);
            return Map.of("formId", root.path("formId").asText(), "formUrl", root.path("responderUri").asText());
        } catch (Exception e) {
            throw new RuntimeException("Invalid Protocol Response", e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseClassification(String json) {
        try {
            String cleaned = json.replaceAll("```json\\s*", "").replaceAll("```", "").trim();
            return objectMapper.readValue(cleaned, Map.class);
        } catch (Exception e) {
            return Map.of("classification", "DATA_SUBMISSION");
        }
    }

    private String buildRawEmail(String from, String to, String subject, String body) {
        String emailContent = String.format(
                "From: %s\r\nTo: %s\r\nSubject: %s\r\nMIME-Version: 1.0\r\nContent-Type: text/plain; charset=UTF-8\r\n\r\n%s",
                from, to, subject, body);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(emailContent.getBytes());
    }
}
