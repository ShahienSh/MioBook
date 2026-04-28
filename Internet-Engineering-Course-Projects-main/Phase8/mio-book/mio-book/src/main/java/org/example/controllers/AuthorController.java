package org.example.controllers;

import org.example.API.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.example.services.MioBook;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {
    @Autowired
    private MioBook mioBook;

    @GetMapping
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> get_authors() {
        Map<String, Object> request = Map.of("page", "1", "limit", "10");
        Map<String, Object> response = mioBook.show_authors(request);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @PostMapping
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> add_author(@RequestBody Map<String, Object> authorData) {
        authorData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.add_author(authorData);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @GetMapping("/{name}")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> show_author_details(@PathVariable String name) {
        Map<String, Object> request = new HashMap<>();
        request.put("name", name);
        Map<String, Object> response = mioBook.show_author_details(request);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }
}