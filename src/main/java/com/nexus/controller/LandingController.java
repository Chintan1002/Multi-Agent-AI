package com.nexus.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * LandingController
 */
@Controller
public class LandingController {

    @GetMapping("/")
    public String index() {
        return "index";
    }
}
