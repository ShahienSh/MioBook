package controllers;

import API.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import services.MioBook;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/purchase")
public class OrderController {

    @Autowired
    private MioBook mioBook;

    @PostMapping("")
    public ApiResponse<Map<String, Object>> purchase_cart() {
        Map<String, Object> request = new HashMap<>();
        request.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.purchase_cart(request);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @GetMapping("")
    public ApiResponse<Map<String, Object>> show_purchase_history() {
        Map<String, Object> request = new HashMap<>();
        request.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.show_purchase_history(request);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }
}