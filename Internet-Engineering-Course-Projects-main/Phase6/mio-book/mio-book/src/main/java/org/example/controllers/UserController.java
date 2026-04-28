package org.example.controllers;

import org.example.API.ApiResponse;
import org.example.config.RequiresAuthentication;
import org.springframework.beans.factory.annotation.Autowired;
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
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, Object> loginData) {
        Map<String, Object> response = userService.login(loginData);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @PostMapping("/logout")
    @RequiresAuthentication
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> logout() {
        Map<String, Object> response = userService.logout();
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }
}