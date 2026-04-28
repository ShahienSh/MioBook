package org.example.controllers;

import org.example.API.ApiResponse;
import org.example.config.RequiresAuthentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.example.services.UserService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;


    @PostMapping
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> add_user(@RequestBody Map<String, Object> userData) {
        Map<String, Object> response = userService.add_user(userData);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }


    @GetMapping("/{username}")
    @SuppressWarnings("unchecked")
    public ApiResponse<Object> show_user_details(@PathVariable String username) {
        Map<String, Object> request = new HashMap<>();
        request.put("username", username);
        Map<String, Object> response = userService.show_user_details(request);
        return new ApiResponse<Object>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @GetMapping("/auth")
    @RequiresAuthentication
    @SuppressWarnings("unchecked")
    public ApiResponse<Object> get_logged_in_user() {
        Map<String, Object> response = userService.show_logged_in_user();
        String success = response.get("success").toString();
        String message = (String) response.get("message");
        Object data = response.get("data");
        return new ApiResponse<>(success, message, data);
    }


    @PostMapping("/balance")
    @RequiresAuthentication
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> add_credit(@RequestBody Map<String, Object> creditData) {
        Map<String, Object> response = userService.add_credit(creditData);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @GetMapping("/inventory")
    @RequiresAuthentication
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> show_user_books() {
        Map<String, Object> request = new HashMap<>();
        Map<String, Object> response = userService.show_purchased_books(request);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, Object> loginData) {
        String username = (String) loginData.get("username");
        String password = (String) loginData.get("password");
        ResponseEntity<?> response = userService.login(username, password);
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        return new ApiResponse<>(
            response.getStatusCode().is2xxSuccessful() ? "true" : "false",
            body.get("error") != null ? (String) body.get("error") : "Login successful",
            body
        );
    }

    @PostMapping("/logout")
    @RequiresAuthentication
    public ApiResponse<Map<String, Object>> logout() {
        ResponseEntity<?> response = userService.logout();
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        return new ApiResponse<>(
            response.getStatusCode().is2xxSuccessful() ? "true" : "false",
            (String) body.get("message"),
            body
        );
    }
}