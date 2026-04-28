package org.example.controllers;

import org.example.config.GoogleOAuthConfig;
import org.example.models.Address;
import org.example.models.Customer;
import org.example.models.User;
import org.example.models.Wallet;
import org.example.repositories.UserRepository;
import org.example.repositories.WalletRepository;
import org.example.utils.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

@RestController
@RequestMapping("/api/auth/google")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class GoogleAuthController {
    private static final Logger logger = LoggerFactory.getLogger(GoogleAuthController.class);

    private final GoogleOAuthConfig googleOAuthConfig;
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;
    private final RestTemplate restTemplate;

    @Autowired
    public GoogleAuthController(
            GoogleOAuthConfig googleOAuthConfig,
            UserRepository userRepository,
            WalletRepository walletRepository,
            JwtUtils jwtUtils,
            UserDetailsService userDetailsService) {
        this.googleOAuthConfig = googleOAuthConfig;
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
        this.restTemplate = new RestTemplate();
    }

    @GetMapping("/login")
    public ResponseEntity<String> initiateGoogleLogin() {
        String authUrl = googleOAuthConfig.getAuthorizationUrl();
        return ResponseEntity.ok(authUrl);
    }

    @PostMapping("/callback")
    public ResponseEntity<?> handleGoogleCallback(@RequestBody Map<String, String> payload) {
        logger.info("Received Google callback with payload: {}", payload);
        
        String code = payload.get("code");
        if (code == null) {
            logger.error("Authorization code is missing in the payload");
            return ResponseEntity.badRequest().body("Authorization code is required");
        }

        try {
            // Exchange code for access token
            String tokenUrl = "https://oauth2.googleapis.com/token";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(tokenUrl)
                    .queryParam("client_id", googleOAuthConfig.getClientId())
                    .queryParam("client_secret", googleOAuthConfig.getClientSecret())
                    .queryParam("code", code)
                    .queryParam("grant_type", "authorization_code")
                    .queryParam("redirect_uri", googleOAuthConfig.getRedirectUri());

            HttpEntity<?> request = new HttpEntity<>(headers);
            ResponseEntity<Map> tokenResponse = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.POST,
                    request,
                    Map.class
            );

            if (tokenResponse.getStatusCode() != HttpStatus.OK || tokenResponse.getBody() == null) {
                logger.error("Failed to get access token from Google. Status: {}", tokenResponse.getStatusCode());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Failed to get access token from Google");
            }

            String accessToken = (String) tokenResponse.getBody().get("access_token");
            logger.info("Successfully obtained access token");

            // Get user info from Google
            String userInfoUrl = "https://www.googleapis.com/oauth2/v2/userinfo";
            HttpHeaders userInfoHeaders = new HttpHeaders();
            userInfoHeaders.setBearerAuth(accessToken);
            HttpEntity<?> userInfoEntity = new HttpEntity<>(userInfoHeaders);

            logger.info("Requesting user info from Google");
            ResponseEntity<Map> userInfoResponse = restTemplate.exchange(
                    userInfoUrl,
                    HttpMethod.GET,
                    userInfoEntity,
                    Map.class
            );

            logger.info("Received user info from Google: {}", userInfoResponse.getBody());

            if (userInfoResponse.getStatusCode() != HttpStatus.OK || userInfoResponse.getBody() == null) {
                logger.error("Failed to get user info from Google. Status: {}", userInfoResponse.getStatusCode());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Failed to get user info from Google");
            }

            Map<String, String> userInfo = userInfoResponse.getBody();
            String email = userInfo.get("email");
            String name = userInfo.get("name");
            
            logger.info("Processing user with email: {} and name: {}", email, name);

            // Find or create user
            User user = userRepository.findByEmail(email);
            if (user == null) {
                // Generate a random password for Google users
                String randomPassword = UUID.randomUUID().toString();
                
                // Generate a unique username by appending a random string
                String baseUsername = name.replaceAll("[^a-zA-Z0-9]", "");
                String uniqueUsername = baseUsername;
                int counter = 1;
                
                // Keep trying until we find a unique username
                while (userRepository.findByUsername(uniqueUsername) != null) {
                    uniqueUsername = baseUsername + UUID.randomUUID().toString().substring(0, 8);
                    counter++;
                    if (counter > 10) { // Prevent infinite loop
                        throw new RuntimeException("Could not generate unique username after 10 attempts");
                    }
                }
                
                // Create a default address
                Address address = new Address("Unknown", "Unknown");
                
                // Create new user
                Customer customer = new Customer(uniqueUsername, randomPassword, email, address);
                
                // Save customer first
                customer = (Customer) userRepository.save(customer);
                
                // Create and set wallet
                Wallet wallet = new Wallet(customer, 0);
                customer.setWallet(wallet);
                wallet.setCustomer(customer);
                
                // Save wallet
                walletRepository.save(wallet);
                
                // Update user reference
                user = customer;
                logger.info("Created new user for Google login: {}", email);
            }

            // Generate JWT token
            UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
            String token = jwtUtils.generateToken(userDetails);

            // Return token and user info
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("username", user.getUsername());
            response.put("role", user.getRole());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error processing Google callback", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing Google callback: " + e.getMessage());
        }
    }
} 