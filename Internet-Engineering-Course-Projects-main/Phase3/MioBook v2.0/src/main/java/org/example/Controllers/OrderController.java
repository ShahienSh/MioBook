package org.example.Controllers;

import org.example.ApiResponse;
import org.example.MioBook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users/{username}/orders")
public class OrderController {

    @Autowired
    private MioBook mioBook;

    @PostMapping("/purchase")
    public ApiResponse<Map<String, Object>> purchase_cart(@RequestBody Map<String, Object> purchaseData) {
        Map<String, Object> response = mioBook.purchase_cart(purchaseData);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    @GetMapping("")
    public ApiResponse<Map<String, Object>> show_purchase_history(@PathVariable String username) {
        Map<String, Object> request = new HashMap<>();
        request.put("username", username);
        Map<String, Object> response = mioBook.show_purchase_history(request);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }
}