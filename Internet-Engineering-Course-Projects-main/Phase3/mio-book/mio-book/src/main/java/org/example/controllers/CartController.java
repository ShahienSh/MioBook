package controllers;


import API.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import services.MioBook;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    @Autowired
    private MioBook mioBook;

    @PostMapping("")
    public ApiResponse<Map<String, Object>> add_cart(@RequestBody Map<String, Object> cartData) {
        cartData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.add_cart(cartData);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @DeleteMapping("")
    public ApiResponse<Map<String, Object>> remove_cart(@RequestBody Map<String, Object> cartData) {
        cartData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.remove_cart(cartData);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @PostMapping("/borrow")
    public ApiResponse<Map<String, Object>> borrow_book(@RequestBody Map<String, Object> cartData) {
        cartData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.borrow_book(cartData);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @GetMapping("")
    public ApiResponse<Map<String, Object>> show_cart() {
        Map<String, Object> request = new HashMap<>();
        request.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.show_cart(request);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }
}