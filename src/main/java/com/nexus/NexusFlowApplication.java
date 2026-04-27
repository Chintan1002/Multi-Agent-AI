package com.nexus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * NexusFlow — Multi-Agent AI Control Center
 * Java 21 + Spring Boot 3.4 + Project Loom Virtual Threads
 */
@SpringBootApplication
@EnableAsync
public class NexusFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexusFlowApplication.class, args);
    }
}
