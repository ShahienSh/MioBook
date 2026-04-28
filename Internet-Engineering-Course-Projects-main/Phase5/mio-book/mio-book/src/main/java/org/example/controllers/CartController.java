package org.example.controllers;


import org.example.API.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.example.services.MioBook;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    @Autowired
    private MioBook mioBook;

    @PostMapping("")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> add_cart(@RequestBody Map<String, Object> cartData) {
        cartData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.add_cart(cartData);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @DeleteMapping("")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> remove_cart(@RequestBody Map<String, Object> cartData) {
        cartData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.remove_cart(cartData);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @PostMapping("/borrow")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> borrow_book(@RequestBody Map<String, Object> cartData) {
        cartData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.borrow_book(cartData);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @GetMapping("")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> show_cart() {
        Map<String, Object> request = new HashMap<>();
        request.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.show_cart(request);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }
}