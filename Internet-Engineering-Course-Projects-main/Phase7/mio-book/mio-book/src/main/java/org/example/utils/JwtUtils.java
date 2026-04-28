package org.example.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class JwtUtils {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.issuer}")
    private String issuer;

    private Key getSigningKey() {
        byte[] keyBytes = secret.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUsername(String token) {
        try {
            String username = extractClaim(token, Claims::getSubject);
            logger.debug("Extracted username from token: {}", username);
            return username;
        } catch (Exception e) {
            logger.error("Error extracting username from token", e);
            throw e;
        }
    }

    public Date extractExpiration(String token) {
        try {
            Date expiration = extractClaim(token, Claims::getExpiration);
            logger.debug("Extracted expiration from token: {}", expiration);
            return expiration;
        } catch (Exception e) {
            logger.error("Error extracting expiration from token", e);
            throw e;
        }
    }

    @SuppressWarnings("unchecked")
    public List<String> extractAuthorities(String token) {
        try {
            Claims claims = extractAllClaims(token);
            List<String> authorities = (List<String>) claims.get("authorities");
            logger.debug("Extracted authorities from token: {}", authorities);
            return authorities;
        } catch (Exception e) {
            logger.error("Error extracting authorities from token", e);
            throw e;
        }
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        try {
            final Claims claims = extractAllClaims(token);
            return claimsResolver.apply(claims);
        } catch (Exception e) {
            logger.error("Error extracting claim from token", e);
            throw e;
        }
    }

    private Claims extractAllClaims(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            logger.debug("Successfully extracted all claims from token");
            return claims;
        } catch (Exception e) {
            logger.error("Error extracting all claims from token", e);
            throw e;
        }
    }

    private Boolean isTokenExpired(String token) {
        try {
            boolean expired = extractExpiration(token).before(new Date());
            logger.debug("Token expired check: {}", expired);
            return expired;
        } catch (Exception e) {
            logger.error("Error checking token expiration", e);
            throw e;
        }
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        List<String> authorities = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        claims.put("authorities", authorities);
        
        String token = createToken(claims, userDetails.getUsername());
        logger.debug("Generated new token for user: {} with authorities: {}", userDetails.getUsername(), authorities);
        return token;
    }

    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuer(issuer)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)) // 24 hours
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public Boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            final List<String> tokenAuthorities = extractAuthorities(token);
            final List<String> userAuthorities = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            boolean valid = username.equals(userDetails.getUsername()) 
                    && !isTokenExpired(token)
                    && tokenAuthorities.containsAll(userAuthorities)
                    && userAuthorities.containsAll(tokenAuthorities);

            logger.debug("Token validation result for user {}: {}", username, valid);
            if (!valid) {
                logger.debug("Token validation failed - Username match: {}, Expired: {}, Authorities match: {}",
                        username.equals(userDetails.getUsername()),
                        !isTokenExpired(token),
                        tokenAuthorities.containsAll(userAuthorities) && userAuthorities.containsAll(tokenAuthorities));
            }
            return valid;
        } catch (Exception e) {
            logger.error("Error validating token", e);
            return false;
        }
    }
} 