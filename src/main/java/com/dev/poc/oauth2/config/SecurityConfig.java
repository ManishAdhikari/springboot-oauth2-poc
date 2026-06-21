package com.dev.poc.oauth2.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
@Slf4j
public class SecurityConfig {

    private final OAuth2AuthorizedClientService clientService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity){
        return httpSecurity.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth ->
                                auth.requestMatchers(HttpMethod.GET, "/").permitAll()
                                        .requestMatchers(HttpMethod.POST, "/add/*").permitAll()
                                .anyRequest().authenticated()
                )
                .oauth2Login(auth ->
                        auth.successHandler(auditTokenSuccessHandler())
                        //auth.defaultSuccessUrl("/login?success=true")
                                .failureUrl("/error")
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                ).build();
    }

    @Bean
    public AuthenticationSuccessHandler auditTokenSuccessHandler() {
        return (request, response, authentication) -> {
            OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;

            // Load the authorized client data
            OAuth2AuthorizedClient client = clientService.loadAuthorizedClient(
                    oauthToken.getAuthorizedClientRegistrationId(),
                    oauthToken.getName()
            );

            log.info("=== GOOGLE OAUTH2 TOKENS ===");
            log.info("Access Token: {}", client.getAccessToken().getTokenValue());
            log.info("Access Token type: {}", client.getAccessToken().getTokenType());
            log.info("Access Token iat: {}", client.getAccessToken().getIssuedAt());
            log.info("Access Token eat: {}", client.getAccessToken().getExpiresAt());
            log.info("Access Token scopes: {}", client.getAccessToken().getScopes());

            if (client.getRefreshToken() != null) {
                log.info("Refresh Token: {}", client.getRefreshToken().getTokenValue());
            } else {
                log.info("Refresh Token: [Not provided. Clear app access in Google settings to reset]");
            }
            log.info("============================");

            // Redirect the user to their original destination
            response.sendRedirect("/home");
        };
    }
}
