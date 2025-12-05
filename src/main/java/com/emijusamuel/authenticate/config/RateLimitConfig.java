// package com.emijusamuel.authenticate.config;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.context.annotation.Profile;

// import com.emijusamuel.authenticate.service.InMemoryRateLimitService;
// import com.emijusamuel.authenticate.service.RateLimitService;

// @Configuration
// public class RateLimitConfig {

//     @Bean
//     @Profile("!redis")

//     public RateLimitService inMemoryRateLimitService() {
// return new InMemoryRateLimitService();

// }
// }
