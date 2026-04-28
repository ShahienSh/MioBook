package org.example.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.API.ApiResponse;
import org.example.models.User;
import org.example.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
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
    private JwtUtils jwtUtils;

    /**
     * Intercepts method calls to protected API endpoints and checks for valid authentication.
     * 
     * @param joinPoint The intercepted method call
     * @return The result of the method call, or an error response if authentication fails
     * @throws Throwable If an error occurs during method execution
     */
    @Around("@annotation(org.example.config.RequiresAuthentication)")
    public Object checkAuthentication(ProceedingJoinPoint joinPoint) throws Throwable {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            return createAuthenticationErrorResponse("Authentication required. Please login.");
        }
        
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