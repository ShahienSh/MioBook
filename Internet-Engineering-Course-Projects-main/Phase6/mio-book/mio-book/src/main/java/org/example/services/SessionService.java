package org.example.services;

import org.example.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class SessionService {

    private static final String SESSION_KEY_PREFIX = "user_session:";
    private static final String USERNAME_KEY_PREFIX = "username:";
    private static final long SESSION_TIMEOUT = 20; // Session timeout in minutes

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * Initializes the session service by clearing any existing sessions
     */
    @PostConstruct
    public void init() {
        clearAllSessions();
    }
    
    /**
     * Clears all existing sessions from Redis
     */
    public void clearAllSessions() {
        // Delete all session keys
        Set<String> sessionKeys = redisTemplate.keys(SESSION_KEY_PREFIX + "*");
        if (sessionKeys != null && !sessionKeys.isEmpty()) {
            redisTemplate.delete(sessionKeys);
        }
        
        // Delete all username keys
        Set<String> usernameKeys = redisTemplate.keys(USERNAME_KEY_PREFIX + "*");
        if (usernameKeys != null && !usernameKeys.isEmpty()) {
            redisTemplate.delete(usernameKeys);
        }
        
        System.out.println("Cleared all Redis sessions");
    }

    /**
     * Creates a new session for a user and returns the session token
     * @param user The user to create a session for
     * @return The session token
     */
    public String createSession(User user) {
        // Generate a unique session ID
        String sessionId = UUID.randomUUID().toString();
        String sessionKey = SESSION_KEY_PREFIX + sessionId;
        String usernameKey = USERNAME_KEY_PREFIX + user.getUsername();
        
        // Store user object in Redis with the session ID as key
        redisTemplate.opsForValue().set(sessionKey, user);
        
        // Store session ID with username as key for quick lookup
        redisTemplate.opsForValue().set(usernameKey, sessionId);
        
        // Set expiration time for both keys
        redisTemplate.expire(sessionKey, SESSION_TIMEOUT, TimeUnit.MINUTES);
        redisTemplate.expire(usernameKey, SESSION_TIMEOUT, TimeUnit.MINUTES);
        
        return sessionId;
    }

    /**
     * Gets a user from a session token
     * @param sessionId The session token
     * @return The user object, or null if the session is invalid
     */
    public User getUserFromSession(String sessionId) {
        String sessionKey = SESSION_KEY_PREFIX + sessionId;
        
        // Get user object from Redis
        Object userObj = redisTemplate.opsForValue().get(sessionKey);
        
        // Check if the retrieved object is a User
        if (userObj instanceof User) {
            User user = (User) userObj;
            // If user exists, refresh the session
            refreshSession(sessionId);
            return user;
        } else if (userObj != null) {
            // Log error or handle the case where the object is not a User
            System.err.println("Retrieved object is not a User: " + userObj.getClass().getName());
        }
        
        return null;
    }

    /**
     * Gets a session ID for a username
     * @param username The username
     * @return The session ID, or null if no session exists
     */
    public String getSessionIdByUsername(String username) {
        String usernameKey = USERNAME_KEY_PREFIX + username;
        return (String) redisTemplate.opsForValue().get(usernameKey);
    }

    /**
     * Invalidates a session
     * @param sessionId The session token to invalidate
     */
    public void invalidateSession(String sessionId) {
        // Get the user associated with this session
        User user = getUserFromSession(sessionId);
        
        if (user != null) {
            String sessionKey = SESSION_KEY_PREFIX + sessionId;
            String usernameKey = USERNAME_KEY_PREFIX + user.getUsername();
            
            // Remove both keys
            redisTemplate.delete(sessionKey);
            redisTemplate.delete(usernameKey);
        }
    }

    /**
     * Refreshes the expiration time of a session
     * @param sessionId The session token to refresh
     */
    public void refreshSession(String sessionId) {
        String sessionKey = SESSION_KEY_PREFIX + sessionId;
        Object userObj = redisTemplate.opsForValue().get(sessionKey);
        
        if (userObj instanceof User) {
            User user = (User) userObj;
            String usernameKey = USERNAME_KEY_PREFIX + user.getUsername();
            
            // Refresh expiration time
            redisTemplate.expire(sessionKey, SESSION_TIMEOUT, TimeUnit.MINUTES);
            redisTemplate.expire(usernameKey, SESSION_TIMEOUT, TimeUnit.MINUTES);
        }
    }
} 