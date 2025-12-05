package com.emijusamuel.authenticate.filter;

import java.io.IOException;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.emijusamuel.authenticate.service.RateLimitService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(1)
public class RateLimitFilter extends OncePerRequestFilter{

    private final RateLimitService rateLimitService;

    public RateLimitFilter(RateLimitService rateLimitService) {
    this.rateLimitService = rateLimitService;
    }

    @Override
protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
throws ServletException, IOException {


String path = request.getRequestURI();
String clientIp = extractClientIP(request);


if ("/api/v1.0/login".equals(path) || "/api/v1.0/register".equals(path)) {
// ip key
String ipKey = "ip:" + clientIp + ":" + path;
boolean ipAllowed = rateLimitService.tryConsume(ipKey, 1);
if (!ipAllowed) {
sendTooMany(response, 3600);
return;
}


// if username is provided in parameter (form) - but for JSON we handle per-user in controller
}


filterChain.doFilter(request, response);
}


private void sendTooMany(HttpServletResponse response, long retryAfterSeconds) throws IOException {
response.setStatus(429);
response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
response.setContentType("application/json");
response.getWriter().write("{\"error\":\"Too many requests\", \"retryAfterSeconds\":" + retryAfterSeconds + "}");
}


private String extractClientIP(HttpServletRequest request) {
String xf = request.getHeader("X-Forwarded-For");
if (xf == null) return request.getRemoteAddr();
return xf.split(",")[0].trim();
}

}
