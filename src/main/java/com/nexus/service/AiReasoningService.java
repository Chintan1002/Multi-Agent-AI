package com.nexus.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.util.List;
import java.util.Map;

/**
 * AiReasoningService — The "Director" (Pass 1 Reasoning)
 * Using Gemini 2.0 Flash Lite for high-capacity, next-gen reasoning.
 */
@Service
public class AiReasoningService {

        private static final Logger log = LoggerFactory.getLogger(AiReasoningService.class);

        private final WebClient webClient;

        @Value("${gemini.api-key}")
        private String geminiApiKey;

        public AiReasoningService(WebClient.Builder webClientBuilder) {
                // v1beta gemini-2.0-flash-lite is the optimized path for this account
                this.webClient = webClientBuilder.baseUrl(
                                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash-lite:generateContent")
                                .build();
        }

        private String callGemini(String prompt) {
                if (geminiApiKey == null || geminiApiKey.isEmpty()) {
                        throw new RuntimeException("GEMINI_API_KEY is missing!");
                }

                log.info("[Director] Contacting Gemini 2.0 Lite Node...");
                Map<String, Object> body = Map.of(
                                "contents", List.of(
                                                Map.of("parts", List.of(Map.of("text", prompt)))));

                try {
                        Map response = webClient.post()
                                        .uri(uriBuilder -> uriBuilder.queryParam("key", geminiApiKey).build())
                                        .bodyValue(body)
                                        .retrieve()
                                        .bodyToMono(Map.class)
                                        .block();

                        if (response != null && response.containsKey("candidates")) {
                                List candidates = (List) response.get("candidates");
                                if (!candidates.isEmpty()) {
                                        Map candidate = (Map) candidates.get(0);
                                        Map content = (Map) candidate.get("content");
                                        List parts = (List) content.get("parts");
                                        String result = (String) ((Map) parts.get(0)).get("text");
                                        return result != null ? result.trim() : "";
                                }
                        }
                        throw new RuntimeException("Model returned an empty response.");
                } catch (WebClientResponseException e) {
                        String errorBody = e.getResponseBodyAsString();
                        log.error("[Director] AI response error: {}", errorBody);
                        throw new RuntimeException("Nexus AI Node Error: " + e.getStatusCode());
                } catch (Exception e) {
                        log.error("[Director] Connection failure: {}", e.getMessage());
                        throw new RuntimeException("Critical failure mapping AI Node: " + e.getMessage());
                }
        }

        public String refineImagePrompt(String rawInput, String style) {
                String prompt = "Act as an Art Director. Refine this into a detail-rich prompt (Style: " + style + "): "
                                + rawInput;
                return callGemini(prompt);
        }

        public String generateCinemaScript(String enrichedInput) {
                String prompt = "Act as a Screenwriter. Generate a film script for: " + enrichedInput;
                return callGemini(prompt);
        }

        public String classifyFormResponse(String responseText) {
                String prompt = "Classify feedback [SUPPORT_REQUEST, GENERAL_QUERY, DATA_SUBMISSION, SPAM]. JSON only. Text: "
                                + responseText;
                return callGemini(prompt);
        }
}
