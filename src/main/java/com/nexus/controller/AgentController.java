package com.nexus.controller;

import com.nexus.entity.AgentLog;
import com.nexus.entity.GoogleForm;
import com.nexus.entity.User;
import com.nexus.service.NexusUserService;
import com.nexus.service.agents.AutomationAgent;
import com.nexus.service.agents.CinemaProducerAgent;
import com.nexus.service.agents.CreativeDirectorAgent;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AgentController
 * Manages the UI for the 3 agents. Provides HTMX fragments for results.
 */
@Controller
@RequestMapping("/agents")
public class AgentController {

    private final NexusUserService userService;
    private final CreativeDirectorAgent imageAgent;
    private final CinemaProducerAgent cinemaAgent;
    private final AutomationAgent automationAgent;

    public AgentController(NexusUserService userService,
            CreativeDirectorAgent imageAgent,
            CinemaProducerAgent cinemaAgent,
            AutomationAgent automationAgent) {
        this.userService = userService;
        this.imageAgent = imageAgent;
        this.cinemaAgent = cinemaAgent;
        this.automationAgent = automationAgent;
    }

    // ─── AGENT A: IMAGE ARCHITECT ─────────────────────────────────────────────

    @GetMapping("/image")
    public String imageAgentPage() {
        return "agents/image-agent";
    }

    @PostMapping("/image/generate")
    public String generateImage(@AuthenticationPrincipal OidcUser principal,
            @RequestParam String rawPrompt,
            @RequestParam String style,
            Model model) {
        try {
            User user = userService.getOrCreateUser(principal);
            AgentLog result = imageAgent.generateAdCreative(user, rawPrompt, style);
            model.addAttribute("success", true);
            model.addAttribute("result", result);
        } catch (Exception e) {
            model.addAttribute("success", false);
            model.addAttribute("error", e.getMessage());
        }
        return "fragments/image-result :: imageResult";
    }

    // ─── AGENT B: CINEMA PRODUCER ─────────────────────────────────────────────

    @GetMapping("/cinema")
    public String cinemaAgentPage() {
        return "agents/cinema-agent";
    }

    @PostMapping("/cinema/produce")
    public String produceVideo(@AuthenticationPrincipal OidcUser principal,
            @RequestParam String rawConcept,
            @RequestParam String genre,
            Model model) {
        try {
            User user = userService.getOrCreateUser(principal);
            AgentLog result = cinemaAgent.produceScript(user, rawConcept, genre);
            model.addAttribute("success", true);
            model.addAttribute("result", result);
        } catch (Exception e) {
            model.addAttribute("success", false);
            model.addAttribute("error", e.getMessage());
        }
        return "fragments/cinema-result :: cinemaResult";
    }

    // ─── AGENT C: SMART AUTOMATOR ─────────────────────────────────────────────

    @GetMapping("/automator")
    public String automatorAgentPage(@AuthenticationPrincipal OidcUser principal, Model model) {
        User user = userService.getOrCreateUser(principal);
        model.addAttribute("forms", automationAgent.getUserForms(user));
        return "agents/automator-agent";
    }

    @PostMapping("/automator/create-form")
    public String createForm(@AuthenticationPrincipal OidcUser principal,
            @RequestParam String formTitle,
            @RequestParam(required = false) List<String> fieldNames,
            @RequestParam(required = false) List<String> fieldTypes,
            Model model) {
        try {
            User user = userService.getOrCreateUser(principal);

            List<Map<String, String>> fields = new ArrayList<>();
            if (fieldNames != null && fieldTypes != null) {
                for (int i = 0; i < Math.min(fieldNames.size(), fieldTypes.size()); i++) {
                    String name = fieldNames.get(i);
                    String type = fieldTypes.get(i);
                    if (!name.isBlank()) {
                        fields.add(Map.of("name", name, "type", type));
                    }
                }
            }

            GoogleForm form = automationAgent.createForm(user, formTitle, fields);

            model.addAttribute("success", true);
            model.addAttribute("form", form);
        } catch (Exception e) {
            model.addAttribute("success", false);
            model.addAttribute("error", e.getMessage());
        }
        return "fragments/form-result :: formResult";
    }
}
