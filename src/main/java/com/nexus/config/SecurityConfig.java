package com.nexus.config;

import com.nexus.service.NexusUserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * SecurityConfig — The "Nexus Gate"
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

        private final NexusUserService nexusUserService;
        private final ClientRegistrationRepository clientRegistrationRepository;

        public SecurityConfig(NexusUserService nexusUserService,
                        ClientRegistrationRepository clientRegistrationRepository) {
                this.nexusUserService = nexusUserService;
                this.clientRegistrationRepository = clientRegistrationRepository;
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/", "/login", "/error", "/css/**", "/js/**",
                                                                "/images/**", "/webjars/**")
                                                .permitAll()
                                                .requestMatchers("/api/webhook/**").permitAll()
                                                .anyRequest().authenticated())
                                .oauth2Login(oauth2 -> oauth2
                                                .loginPage("/")
                                                .defaultSuccessUrl("/dashboard", true)
                                                .authorizationEndpoint(authorization -> authorization
                                                                .authorizationRequestResolver(
                                                                                authorizationRequestResolver()) // Forces
                                                                                                                // Account
                                                                                                                // Picker
                                                )
                                                .successHandler(nexusAuthSuccessHandler())
                                                .failureUrl("/?error=true")
                                                .userInfoEndpoint(
                                                                userInfo -> userInfo.oidcUserService(nexusUserService)))
                                .logout(logout -> logout
                                                .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "GET"))
                                                .logoutSuccessUrl("/")
                                                .deleteCookies("JSESSIONID")
                                                .invalidateHttpSession(true)
                                                .clearAuthentication(true))
                                .csrf(csrf -> csrf
                                                .ignoringRequestMatchers("/api/webhook/**", "/agents/**"));

                return http.build();
        }

        /**
         * Custom resolver to add 'prompt=select_account' to the Google login request.
         */
        private OAuth2AuthorizationRequestResolver authorizationRequestResolver() {
                DefaultOAuth2AuthorizationRequestResolver resolver = new DefaultOAuth2AuthorizationRequestResolver(
                                clientRegistrationRepository, "/oauth2/authorization");

                resolver.setAuthorizationRequestCustomizer(customizer -> customizer
                                .additionalParameters(params -> params.put("prompt", "select_account")));

                return resolver;
        }

        @Bean
        public AuthenticationSuccessHandler nexusAuthSuccessHandler() {
                return new NexusAuthSuccessHandler(nexusUserService);
        }
}
