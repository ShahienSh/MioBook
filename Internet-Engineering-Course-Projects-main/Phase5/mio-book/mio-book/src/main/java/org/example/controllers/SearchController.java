package org.example.controllers;

import org.example.API.ApiResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.example.services.MioBook;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
public class SearchController {
    @Autowired
    private MioBook mioBook;

    @GetMapping("/title")
    @SuppressWarnings("unchecked")
    public ApiResponse<Object> search_books_by_title(@RequestParam(required = false, defaultValue = "") String title) {
        Map<String, Object> request = new HashMap<>();
        request.put("title", title);
        Map<String, Object> response = mioBook.search_books_by_title(request);
        return new ApiResponse<Object>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @GetMapping("/author")
    @SuppressWarnings("unchecked")
    public ApiResponse<Object> search_books_by_author(@RequestParam(required = false, defaultValue = "") String name) {
        Map<String, Object> request = new HashMap<>();
        request.put("name", name);
        Map<String, Object> response = mioBook.search_books_by_author(request);
        return new ApiResponse<Object>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }


    @GetMapping("/genre")
    @SuppressWarnings("unchecked")
    public ApiResponse<Object> search_books_by_genre(@RequestParam(required = false, defaultValue = "") String genre) {
        Map<String, Object> request = new HashMap<>();
        request.put("genre", genre);
        Map<String, Object> response = mioBook.search_books_by_genre(request);
        return new ApiResponse<Object>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @GetMapping("/year")
    @SuppressWarnings("unchecked")
    public ApiResponse<Object> search_books_by_year(@RequestParam(required = false, defaultValue = "") String from, @RequestParam(required = false, defaultValue = "") String to) {
        Map<String, Object> request = new HashMap<>();
        request.put("from", from);
        request.put("to", to);
        Map<String, Object> response = mioBook.search_books_by_year(request);
        return new ApiResponse<Object>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @GetMapping("")
    @SuppressWarnings("unchecked")
    public ApiResponse<Object> search(@RequestParam(required = false, defaultValue = "") String title,
                                      @RequestParam(required = false, defaultValue = "") String name,
                                      @RequestParam(required = false, defaultValue = "") String genre,
                                @RequestParam(required = false, defaultValue = "") String from,
                                      @RequestParam(required = false, defaultValue = "") String to,
                                      @RequestParam(required = false, defaultValue = "rating") String sort_by,
                                      @RequestParam(required = false, defaultValue = "asc") String sort_order,
                                      @RequestParam(required = false, defaultValue = "1") String page,
                                      @RequestParam(required = false, defaultValue = "10") String limit) {
        Map<String, Object> request = new HashMap<>();
        request.put("title", title);
        request.put("name", name);
        request.put("genre", genre);
        request.put("from", from);
        request.put("to", to);
        request.put("sort_by", sort_by);
        request.put("sort_order", sort_order);
        request.put("page", page);
        request.put("limit", limit);
        Map<String, Object> response = mioBook.search_books(request);
        return new ApiResponse<Object>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

}
