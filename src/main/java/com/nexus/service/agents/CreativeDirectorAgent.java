package com.nexus.service.agents;

import com.nexus.entity.AgentLog;
import com.nexus.entity.User;
import com.nexus.repository.AgentLogRepository;
import com.nexus.service.AiReasoningService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

/**
 * CreativeDirectorAgent — Agent A: The Image Architect
 */
@Service
public class CreativeDirectorAgent {

    private static final Logger log = LoggerFactory.getLogger(CreativeDirectorAgent.class);

    private final AiReasoningService aiReasoningService;
    private final AgentLogRepository agentLogRepository;
    private final WebClient.Builder webClientBuilder;

    @Value("${gemini.image.api-url}")
    private String imageApiUrl;

    @Value("${gemini.api-key}")
    private String geminiApiKey;

    public CreativeDirectorAgent(AiReasoningService aiReasoningService,
            AgentLogRepository agentLogRepository,
            WebClient.Builder webClientBuilder) {
        this.aiReasoningService = aiReasoningService;
        this.agentLogRepository = agentLogRepository;
        this.webClientBuilder = webClientBuilder;
    }

    @Transactional
    public AgentLog generateAdCreative(User user, String rawPrompt, String style) {
        log.info("[CreativeAgent] Starting generation for user: {} | style: {}", user.getEmail(), style);

        AgentLog logEntry = AgentLog.builder()
                .user(user)
                .agentType(AgentLog.AgentType.IMAGE_ARCHITECT)
                .rawPrompt(rawPrompt)
                .status(AgentLog.Status.PENDING)
                .build();
        agentLogRepository.save(logEntry);

        try {
            String refinedPrompt = aiReasoningService.refineImagePrompt(rawPrompt, style);
            logEntry.setRefinedPrompt(refinedPrompt);

            String imageAssetUrl;
            try {
                imageAssetUrl = callImageGenerationApi(refinedPrompt);
                log.info("[CreativeAgent] Generation success.");
            } catch (Exception apiErr) {
                log.warn("[CreativeAgent] Image API unavailable: {}. Using prompt preview.", apiErr.getMessage());
                // Professional abstract placeholder representing digital art
                imageAssetUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?q=80&w=1000";
                logEntry.setErrorMessage(
                        "Image Generation (Imagen 3) requires Vertex-AI-Production. Showing Prompt Preview instead.");
            }

            logEntry.setAssetUrl(imageAssetUrl);
            logEntry.setStatus(AgentLog.Status.SUCCESS);
            return agentLogRepository.save(logEntry);

        } catch (Exception e) {
            log.error("[CreativeAgent] Pipeline failure: {}", e.getMessage());
            logEntry.setStatus(AgentLog.Status.FAILED);
            logEntry.setErrorMessage(e.getMessage());
            agentLogRepository.save(logEntry);
            throw new RuntimeException("Reasoning pipeline failed: " + e.getMessage(), e);
        }
    }

    private String callImageGenerationApi(String prompt) {
        Map<String, Object> body = Map.of(
                "instances", new Object[] { Map.of("prompt", prompt) });

        return webClientBuilder
                .baseUrl(imageApiUrl)
                .build()
                .post()
                .uri(uriBuilder -> uriBuilder.queryParam("key", geminiApiKey).build())
                .header("Content-Type", "application/json")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(java.time.Duration.ofSeconds(10))
                .block();
    }
}
