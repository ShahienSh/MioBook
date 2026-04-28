package controllers;

import API.ApiResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import services.MioBook;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private MioBook mioBook;


    @PostMapping
    public ApiResponse<Map<String, Object>> add_user(@RequestBody Map<String, Object> userData) {
        Map<String, Object> response = mioBook.add_user(userData);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }


    @GetMapping("/{username}")
    public ApiResponse<Object> show_user_details(@PathVariable String username) {
        Map<String, Object> request = new HashMap<>();
        request.put("username", username);
        Map<String, Object> response = mioBook.show_user_details(request);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @GetMapping("/auth")
    public ApiResponse<Object> get_logged_in_user() {
        Map<String, Object> response = mioBook.show_logged_in_user();
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }


    @PostMapping("/balance")
    public ApiResponse<Map<String, Object>> add_credit(@RequestBody Map<String, Object> creditData) {
        creditData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.add_credit(creditData);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @GetMapping("/inventory")
    public ApiResponse<Map<String, Object>> show_purchased_books() {
        Map<String, Object> request = new HashMap<>();
        request.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.show_purchased_books(request);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, Object> loginData) {
        Map<String, Object> response = mioBook.login(loginData);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @PostMapping("/logout")
    public ApiResponse<Map<String, Object>> logout() {
        Map<String, Object> response = mioBook.logout();
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }
}