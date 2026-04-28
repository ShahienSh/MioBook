package org.example.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.API.ApiResponse;
import org.example.models.User;
import org.example.services.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Aspect for handling authentication in protected API endpoints.
 * This ensures that users are authenticated before accessing protected resources.
 */
@Aspect
@Component
public class AuthenticationAspect {

    @Autowired
    private SessionService sessionService;

    /**
     * Intercepts method calls to protected API endpoints and checks for valid authentication.
     * 
     * @param joinPoint The intercepted method call
     * @return The result of the method call, or an error response if authentication fails
     * @throws Throwable If an error occurs during method execution
     */
    @Around("@annotation(org.example.config.RequiresAuthentication)")
    public Object checkAuthentication(ProceedingJoinPoint joinPoint) throws Throwable {
        // Get the session ID from the thread-local context
        String sessionId = UserSessionContext.getSessionId();
        
        // If no session ID is present, return an authentication error
        if (sessionId == null) {
            return createAuthenticationErrorResponse("Authentication required. Please login.");
        }
        
        // Get the user from the session
        User user = sessionService.getUserFromSession(sessionId);
        
        // If the session is invalid or expired, return an authentication error
        if (user == null) {
            return createAuthenticationErrorResponse("Session expired or invalid. Please login again.");
        }
        
        // Authentication is successful, proceed with the method call
        return joinPoint.proceed();
    }
    
    /**
     * Creates a standardized error response for authentication failures.
     * 
     * @param message The error message
     * @return An ApiResponse containing the error response
     */
    private ApiResponse<Map<String, Object>> createAuthenticationErrorResponse(String message) {
        Map<String, Object> errorData = new HashMap<>();
        errorData.put("error", "UNAUTHORIZED");
        errorData.put("status", 401);
        
        return new ApiResponse<>("false", message, errorData);
    }
} 