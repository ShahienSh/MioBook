package org.example.Controllers;

import org.example.ApiResponse;
import org.example.MioBook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private MioBook mioBook;

    //Fix
    @PostMapping
    public ApiResponse<Map<String, Object>> add_user(@RequestBody Map<String, Object> userData) {
        Map<String, Object> response = mioBook.add_user(userData);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    //Fix
    @GetMapping("/{username}")
    public ApiResponse<Map<String, Object>> show_user_details(@PathVariable String username) {
        Map<String, Object> request = new HashMap<>();
        request.put("username", username);
        Map<String, Object> response = mioBook.show_user_details(request);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    //Fix شخصی
    @PostMapping("/{username}/balance")
    public ApiResponse<Map<String, Object>> add_credit(@RequestBody Map<String, Object> creditData, @PathVariable String username) {
        //creditData.put("username", mioBook.getLogged_in_user());
        creditData.put("username", username);
        Map<String, Object> response = mioBook.add_credit(creditData);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    //Fix شخصی


    //Fix شخصی
    @GetMapping("/{username}/inventory")
    public ApiResponse<Map<String, Object>> show_purchased_books(@PathVariable String username) {
        Map<String, Object> request = new HashMap<>();
        request.put("username", username);
        Map<String, Object> response = mioBook.show_purchased_books(request);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    //Fix
    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, Object> loginData) {
        Map<String, Object> response = mioBook.login(loginData);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    //Fix
    @PostMapping("/logout")
    public ApiResponse<Map<String, Object>> logout(@RequestBody Map<String, Object> logoutData) {
        Map<String, Object> response = mioBook.logout(logoutData);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }
}