package org.example.Controllers;

import org.example.ApiResponse;
import org.example.MioBook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private MioBook mioBook;

    //Fix شخصی
    @PostMapping
    public ApiResponse<Map<String, Object>> add_book(@RequestBody Map<String, Object> bookData) {
        //bookData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.add_book(bookData);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    //Fix
    @GetMapping("/{title}")
    public ApiResponse<Map<String, Object>> show_book_details(@PathVariable String title) {
        Map<String, Object> request = new HashMap<>();
        request.put("title", title);
        Map<String, Object> response = mioBook.show_book_details(request);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    //Fix شخصی
    @GetMapping("/{title}/content")
    public ApiResponse<Map<String, Object>> show_book_content(@PathVariable String title) {
        Map<String, Object> request = new HashMap<>();
        request.put("title", title);
        //request.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.show_book_content(request);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    //Fix
    @GetMapping("/{title}/reviews")
    public ApiResponse<Map<String, Object>> show_book_reviews(@PathVariable String title) {
        Map<String, Object> request = new HashMap<>();
        request.put("title", title);
        Map<String, Object> response = mioBook.show_book_reviews(request);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }
    //Fix
    @PostMapping("/{title}/reviews")
    public ApiResponse<Map<String, Object>> add_review(@RequestBody Map<String, Object> reviewData, @PathVariable String title) {
        //reviewData.put("username", mioBook.getLogged_in_user());
        reviewData.put("title", title);
        Map<String, Object> response = mioBook.add_review(reviewData);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }
}