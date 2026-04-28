package org.example.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter to extract session IDs from HTTP request headers and set them in the UserSessionContext.
 * This ensures that the SessionService can retrieve the correct user for each request.
 */
@Component
public class SessionFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        
        try {
            // Extract the session ID from the Authorization header
            String authHeader = request.getHeader(AUTHORIZATION_HEADER);
            
            if (authHeader != null && !authHeader.isEmpty()) {
                // Remove "Bearer " prefix if present
                String sessionId = authHeader;
                if (authHeader.startsWith("Bearer ")) {
                    sessionId = authHeader.substring(7);
                }
                
                // Set the session ID in the thread-local context
                UserSessionContext.setSessionId(sessionId);
            }
            
            // Continue with the filter chain
            filterChain.doFilter(request, response);
        } finally {
            // Always clear the thread-local context after the request is processed
            // to prevent memory leaks and session mixups
            UserSessionContext.clear();
        }
    }
} 