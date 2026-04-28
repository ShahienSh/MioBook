package org.example.config;

/**
 * A utility class to store and retrieve session information in ThreadLocal variables.
 * In a real application, this would be replaced with proper session handling through
 * cookies or tokens in HTTP requests.
 */
public class UserSessionContext {
    
    private static final ThreadLocal<String> sessionId = new ThreadLocal<>();
    
    /**
     * Sets the session ID for the current thread
     * @param id The session ID
     */
    public static void setSessionId(String id) {
        sessionId.set(id);
    }
    
    /**
     * Gets the session ID for the current thread
     * @return The session ID, or null if not set
     */
    public static String getSessionId() {
        return sessionId.get();
    }
    
    /**
     * Clears the session ID for the current thread
     */
    public static void clear() {
        sessionId.remove();
    }
} 