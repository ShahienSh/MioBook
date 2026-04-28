package org.example.controllers;

import org.example.API.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.example.services.MioBook;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookController {
    @Autowired
    private MioBook mioBook;

    @GetMapping
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> get_books(@RequestParam(required = false) String title,
                                                      @RequestParam(required = false) String name,
                                                      @RequestParam(required = false) String genre,
                                                      @RequestParam(required = false) String from,
                                                      @RequestParam(required = false) String to,
                                                      @RequestParam(required = false) String sort_by,
                                                      @RequestParam(required = false) String sort_order,
                                                      @RequestParam(required = false, defaultValue = "1") String page,
                                                      @RequestParam(required = false, defaultValue = "10") String limit) {
        Map<String, Object> request = new HashMap<>();
        if (title != null) request.put("title", title);
        if (name != null) request.put("name", name);
        if (genre != null) request.put("genre", genre);
        if (from != null) request.put("from", from);
        if (to != null) request.put("to", to);
        if (sort_by != null) request.put("sort_by", sort_by);
        if (sort_order != null) request.put("sort_order", sort_order);
        request.put("page", page);
        request.put("limit", limit);

        Map<String, Object> response = mioBook.search_books(request);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @PostMapping
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> add_book(@RequestBody Map<String, Object> bookData) {
        bookData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.add_book(bookData);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @GetMapping("/{title}")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> show_book_details(@PathVariable String title) {
        Map<String, Object> request = new HashMap<>();
        request.put("title", title);
        Map<String, Object> response = mioBook.show_book_details(request);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @GetMapping("/{title}/content")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> show_book_content(@PathVariable String title) {
        Map<String, Object> request = new HashMap<>();
        request.put("title", title);
        request.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.show_book_content(request);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @GetMapping("/{title}/reviews")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> show_book_reviews(@PathVariable String title,
                                                              @RequestParam(required = false, defaultValue = "1") int page,
                                                              @RequestParam(required = false, defaultValue = "10") int limit) {
        Map<String, Object> request = new HashMap<>();
        request.put("title", title);
        request.put("page", String.valueOf(page));
        request.put("limit", String.valueOf(limit));
        Map<String, Object> response = mioBook.show_book_reviews(request);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }

    @PostMapping("/{title}/reviews")
    @SuppressWarnings("unchecked")
    public ApiResponse<Map<String, Object>> add_review(@RequestBody Map<String, Object> reviewData, @PathVariable String title) {
        reviewData.put("username", mioBook.getLogged_in_user());
        reviewData.put("title", title);
        Map<String, Object> response = mioBook.add_review(reviewData);
        return new ApiResponse<Map<String, Object>>((String) response.get("success").toString(), (String) response.get("message"), (Map<String, Object>) response.get("data"));
    }
}