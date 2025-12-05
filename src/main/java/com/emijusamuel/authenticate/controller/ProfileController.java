package com.emijusamuel.authenticate.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.emijusamuel.authenticate.io.ProfileRequest;
import com.emijusamuel.authenticate.io.ProfileResponse;
import com.emijusamuel.authenticate.service.EmailService;
import com.emijusamuel.authenticate.service.ProfileService;
import com.emijusamuel.authenticate.service.RateLimitService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final EmailService emailService;
    private final RateLimitService rateLimitService;


    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse register(@Valid @RequestBody ProfileRequest request){

        // apply per-email bucket (to reduce abuse on registration)
        String userKey = "register:user:" + request.getEmail().toLowerCase();
        boolean allowed = rateLimitService.tryConsume(userKey, 1);
        if (!allowed) return tooMany();

        ProfileResponse response = profileService.register(request);
        emailService.sendWelcomeEmail(request.getEmail(), request.getName());
        return response;

    }

    @GetMapping("/profile")
    public ProfileResponse getProfile(@CurrentSecurityContext(expression = "authentication?.name") String email){
        if (email == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthenticated");
        }

        // apply per-user profile fetch rate limit
        String userKey = "profile:user:" + email.toLowerCase();
        boolean allowed = rateLimitService.tryConsume(userKey, 1);
        if (!allowed) return tooMany();

        return profileService.getProfile(email);
    }

    @GetMapping("/health")
    public String healthCheck(){
        return "The application is running";
    }

    private ProfileResponse tooMany() {
        throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many registration attempts, please try again later.");
    }

}
