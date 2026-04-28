package controllers;

import API.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import services.MioBook;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookController {
    @Autowired
    private MioBook mioBook;

    @GetMapping
    public ApiResponse<Map<String, Object>> get_books() {
        Map<String , Object> request = new HashMap<>();
        Map<String, Object> response = mioBook.search_books(request);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> add_book(@RequestBody Map<String, Object> bookData) {
        bookData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.add_book(bookData);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @GetMapping("/{title}")
    public ApiResponse<Map<String, Object>> show_book_details(@PathVariable String title) {
        Map<String, Object> request = new HashMap<>();
        request.put("title", title);
        Map<String, Object> response = mioBook.show_book_details(request);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @GetMapping("/{title}/content")
    public ApiResponse<Map<String, Object>> show_book_content(@PathVariable String title) {
        Map<String, Object> request = new HashMap<>();
        request.put("title", title);
        request.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.show_book_content(request);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @GetMapping("/{title}/reviews")
    public ApiResponse<Map<String, Object>> show_book_reviews(@PathVariable String title, @RequestParam(required = false, defaultValue = "1") int page,
                                                              @RequestParam(required = false, defaultValue = "10") int limit) {
        Map<String, Object> request = new HashMap<>();
        request.put("title", title);
        request.put("page", String.valueOf(page));
        request.put("limit", String.valueOf(limit));
        Map<String, Object> response = mioBook.show_book_reviews(request);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }

    @PostMapping("/{title}/reviews")
    public ApiResponse<Map<String, Object>> add_review(@RequestBody Map<String, Object> reviewData, @PathVariable String title) {
        reviewData.put("username", mioBook.getLogged_in_user());
        reviewData.put("title", title);
        Map<String, Object> response = mioBook.add_review(reviewData);
        return new ApiResponse<>((String) response.get("success").toString(), (String) response.get("message"), response.get("data"));
    }
}