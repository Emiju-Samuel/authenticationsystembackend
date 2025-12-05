package com.emijusamuel.authenticate.controller;

import org.springframework.http.HttpHeaders;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.emijusamuel.authenticate.io.AuthRequest;
import com.emijusamuel.authenticate.io.AuthResponse;
import com.emijusamuel.authenticate.io.ResetPasswordRequest;
import com.emijusamuel.authenticate.service.AppUserDetailsService;
import com.emijusamuel.authenticate.service.ProfileService;
import com.emijusamuel.authenticate.service.RateLimitService;
import com.emijusamuel.authenticate.util.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AppUserDetailsService appUserDetailsService;
    private final JwtUtil jwtUtil;
    private final ProfileService profileService;
    private final RateLimitService rateLimitService;



    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request){

        // apply per-username bucket (to reduce abuse on registration)
        String userKey = "login:user:" + request.getEmail().toLowerCase();
        boolean allowed = rateLimitService.tryConsume(userKey, 1);
        if (!allowed) return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("Too many login attempts. Please try again later.");

        try{
            authenticate(request.getEmail(), request.getPassword());
            final UserDetails userDetails = appUserDetailsService.loadUserByUsername(request.getEmail());
            final String jwtToken = jwtUtil.generateToken(userDetails);
            ResponseCookie cookie = ResponseCookie.from("jwt" ,jwtToken)
            .httpOnly(true)
            .path("/")
            .maxAge(Duration.ofDays(1))
            .sameSite("Strict")
            .build();
            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString())
            .body(new AuthResponse(request.getEmail(), jwtToken));


        } catch(BadCredentialsException ex){
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Email or password is incorrect");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }catch(DisabledException ex){
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Account is disabled");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }catch(Exception ex){
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Authentication failed");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }

    }

    private void authenticate(String email, String password){
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
    }


    @GetMapping("/is-authenticated")
    public ResponseEntity<Boolean> isAuthenticated(@CurrentSecurityContext(expression = "authentication?.name")String email,
                                                   HttpServletRequest request){
        // apply per-username or per-ip bucket to limit abuse
        String userKey;
        if (email != null) {
            userKey = "is-auth:user:" + email.toLowerCase();
        } else {
            userKey = "is-auth:ip:" + request.getRemoteAddr();
        }

        boolean allowed = rateLimitService.tryConsume(userKey, 1);
        if (!allowed) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(false);
        }

        return ResponseEntity.ok(email != null);
    }

    @PostMapping("/send-reset-otp")
    public ResponseEntity<?> sendResetOtp(@RequestParam String email, HttpServletRequest request){

        // apply per-username or per-ip bucket to limit abuse
        String userKey;
        if (email != null) {
            userKey = "is-auth:user:" + email.toLowerCase();
        } else {
            userKey = "is-auth:ip:" + request.getRemoteAddr();
        }

        boolean allowed = rateLimitService.tryConsume(userKey, 1);
        if (!allowed) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("Too many requests. Please try again later.");
        }

        try{
            profileService.sendResetOtp(email);
            return ResponseEntity.ok().build();
        }catch(Exception e){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }


    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request, HttpServletRequest requestObj){

        // apply per-username or per-ip bucket to limit abuse
        String userKey;
        String email = request.getEmail();
        if (email != null) {
            userKey = "is-auth:user:" + email.toLowerCase();
        } else {
            userKey = "is-auth:ip:" + requestObj.getRemoteAddr();
        }

        boolean allowed = rateLimitService.tryConsume(userKey, 1);
        if (!allowed) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("Too many requests. Please try again later.");
        }

        try{
            profileService.resetPassword(request.getEmail(), request.getOtp(), request.getNewPassword());
            return ResponseEntity.ok().build();
        }catch(Exception e){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @PostMapping("/send-otp")
    public void sendverifyOtp(@CurrentSecurityContext(expression = "authentication?.name") String email, HttpServletRequest request){

        // apply per-username or per-ip bucket to limit abuse
        String userKey;
        if (email != null) {
            userKey = "is-auth:user:" + email.toLowerCase();
        } else {
            userKey = "is-auth:ip:" + request.getRemoteAddr();
        }

        boolean allowed = rateLimitService.tryConsume(userKey, 1);
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many requests. Please try again later.");
        }

        try{
            profileService.sendOtp(email);
        }catch(Exception e){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }


    @PostMapping("/verify-otp")
    public void verifyEmail(@RequestBody Map<String, Object> requestBody, @CurrentSecurityContext(expression = "authentication?.name") String email, HttpServletRequest request){

        // apply per-username or per-ip bucket to limit abuse
        String userKey;
        if (email != null) {
            userKey = "is-auth:user:" + email.toLowerCase();
        } else {
            userKey = "is-auth:ip:" + request.getRemoteAddr();
        }

        boolean allowed = rateLimitService.tryConsume(userKey, 1);
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many requests. Please try again later.");
        }

        if(requestBody.get("otp") == null || requestBody.get("otp").toString().isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing details");
        }
        try{
            profileService.verifyOtp(email, requestBody.get("otp").toString());
        }catch(Exception e){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }


    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response){
        ResponseCookie cookie = ResponseCookie.from("jwt", "")
        .httpOnly(true)
        .secure(false)
        .path("/")
        .maxAge(0)
        .sameSite("Strict")
        .build();

        return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie.toString())
        .body("Logged out successfully");
    }

    

}
