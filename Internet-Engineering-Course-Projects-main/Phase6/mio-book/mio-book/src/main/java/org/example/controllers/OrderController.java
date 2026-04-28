package org.example.controllers;

import org.example.API.ApiResponse;
import org.example.config.RequiresAuthentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.example.services.MioBook;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/purchase")
public class OrderController {

    @Autowired
    private MioBook mioBook;

    @PostMapping("")
    @RequiresAuthentication
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> purchase_cart() {
        Map<String, Object> request = new HashMap<>();
        request.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.purchase_cart(request);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @GetMapping("")
    @RequiresAuthentication
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> show_purchase_history() {
        Map<String, Object> request = new HashMap<>();
        request.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.show_purchase_history(request);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }
}