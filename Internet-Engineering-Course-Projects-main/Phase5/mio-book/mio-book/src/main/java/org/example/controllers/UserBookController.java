package org.example.controllers;

import org.example.API.ApiResponse;
import org.example.services.UserBookService;
import org.example.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user-books")
public class UserBookController {

    @Autowired
    private UserBookService userBookService;
    
    @Autowired
    private UserService userService;

    @GetMapping
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> getUserBooks() {
        if (userService.getLoggedInUserObject() == null) {
            return new ApiResponse<>("false", "You must be logged in to view your books", null);
        }
        
        Map<String, Object> response = userBookService.showUserBooks(userService.getLoggedInUserObject());
        return new ApiResponse<>(
            response.get("success").toString(),
            (String) response.get("message"),
            (Map<String, Object>) response.get("data")
        );
    }
    
    @GetMapping("/purchased")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> getPurchasedBooks() {
        if (userService.getLoggedInUserObject() == null) {
            return new ApiResponse<>("false", "You must be logged in to view your purchased books", null);
        }
        
        Map<String, Object> response = userService.show_purchased_books(null);
        return new ApiResponse<>(
            response.get("success").toString(),
            (String) response.get("message"),
            (Map<String, Object>) response.get("data")
        );
    }
    
    @GetMapping("/borrowed")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> getBorrowedBooks() {
        if (userService.getLoggedInUserObject() == null) {
            return new ApiResponse<>("false", "You must be logged in to view your borrowed books", null);
        }
        
        Map<String, Object> response = userBookService.showBorrowedBooks(userService.getLoggedInUserObject());
        return new ApiResponse<>(
            response.get("success").toString(),
            (String) response.get("message"),
            (Map<String, Object>) response.get("data")
        );
    }
} 