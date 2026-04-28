package org.example.controllers;

import org.example.API.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.example.services.MioBook;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

    @Autowired
    private MioBook mioBook;

    @PostMapping("")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> borrow_book(@RequestBody Map<String, Object> borrowData) {
        borrowData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.borrow_book(borrowData);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

} 