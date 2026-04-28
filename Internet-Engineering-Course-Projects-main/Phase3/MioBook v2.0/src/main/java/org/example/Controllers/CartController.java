package org.example.Controllers;

import org.example.ApiResponse;
import org.example.MioBook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users/{username}/carts")
public class CartController {

    @Autowired
    private MioBook mioBook;

    //Fix شخصی
    @PostMapping("")
    public ApiResponse<Map<String, Object>> add_cart(@RequestBody Map<String, Object> cartData, @PathVariable String username) {
        //cartData.put("username", mioBook.getLogged_in_user());
        cartData.put("username", username);
        Map<String, Object> response = mioBook.add_cart(cartData);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    //Fix شخصی
    @DeleteMapping("/{title}")
    public ApiResponse<Map<String, Object>> remove_cart(@RequestBody Map<String, Object> cartData, @PathVariable String username, @PathVariable String title) {
        //cartData.put("username", mioBook.getLogged_in_user());
        cartData.put("username", username);
        cartData.put("title", title);
        Map<String, Object> response = mioBook.remove_cart(cartData);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    //Fix شخصی
    @PostMapping("/borrow")
    public ApiResponse<Map<String, Object>> borrow_book(@RequestBody Map<String, Object> cartData, @PathVariable String username) {
        //cartData.put("username", mioBook.getLogged_in_user());
        cartData.put("username", username);
        Map<String, Object> response = mioBook.borrow_book(cartData);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    //Fix شخصی
    @GetMapping("")
    public ApiResponse<Map<String, Object>> show_cart(@PathVariable String username) {
        Map<String, Object> request = new HashMap<>();
        //request.put("username", mioBook.getLogged_in_user());
        request.put("username", username);
        Map<String, Object> response = mioBook.show_cart(request);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }
}