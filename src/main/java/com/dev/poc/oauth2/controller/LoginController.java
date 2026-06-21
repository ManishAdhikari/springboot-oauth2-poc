package com.dev.poc.oauth2.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@Slf4j
public class LoginController {

    @GetMapping("/")
    public ResponseEntity<String> root() {
        return ResponseEntity.ok("Welcome to spring-boot-oauth2-poc");
    }

    @GetMapping("/home")
    public ResponseEntity<String> login(@AuthenticationPrincipal OAuth2User principal){
        Map<String, Object> attributes = Optional.ofNullable(principal).map(OAuth2User::getAttributes).orElse(Map.of());
        log.info("Principal Attributes:");
        attributes.forEach((k, v) -> log.info("{} = {}", k, v));
        return ResponseEntity.ok("Welcome %s".formatted(attributes.get("given_name")));
    }
}
