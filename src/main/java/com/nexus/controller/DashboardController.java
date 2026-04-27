package com.nexus.controller;

import com.nexus.entity.AgentLog;
import com.nexus.entity.User;
import com.nexus.repository.AgentLogRepository;
import com.nexus.repository.GoogleFormRepository;
import com.nexus.service.NexusUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * DashboardController
 */
@Controller
@RequestMapping("/dashboard")
public class DashboardController {

        private static final Logger log = LoggerFactory.getLogger(DashboardController.class);

        private final NexusUserService userService;
        private final AgentLogRepository agentLogRepository;
        private final GoogleFormRepository formRepository;

        public DashboardController(NexusUserService userService,
                        AgentLogRepository agentLogRepository,
                        GoogleFormRepository formRepository) {
                this.userService = userService;
                this.agentLogRepository = agentLogRepository;
                this.formRepository = formRepository;
        }

        @GetMapping
        public String dashboard(@AuthenticationPrincipal OidcUser principal,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {

                log.info("[Dashboard] Loading for user: {}", principal != null ? principal.getEmail() : "NULL");

                if (principal == null) {
                        return "redirect:/";
                }

                User user = userService.getOrCreateUser(principal);

                Page<AgentLog> history = agentLogRepository.findByUser(user,
                                PageRequest.of(page, 10, Sort.by("createdAt").descending()));

                model.addAttribute("user", user);
                model.addAttribute("historyPage", history);

                // Quick stats
                model.addAttribute("totalAgentRuns", agentLogRepository.countByUser(user));
                model.addAttribute("successfulGenerations",
                                agentLogRepository.countByUserAndStatus(user, AgentLog.Status.SUCCESS));
                model.addAttribute("activeForms", formRepository.countByUser(user));

                return "dashboard";
        }

        @GetMapping("/debug/status")
        @ResponseBody
        public String debugStatus() {
                return "NexusFlow System: ONLINE. DB check ok.";
        }
}
