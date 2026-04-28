package org.example.Controllers;

import org.example.ApiResponse;
import org.example.MioBook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    @Autowired
    private MioBook mioBook;

    //Fix شخصی
    @PostMapping
    public ApiResponse<Map<String, Object>> add_author(@RequestBody Map<String, Object> authorData) {
        //authorData.put("username", mioBook.getLogged_in_user());
        Map<String, Object> response = mioBook.add_author(authorData);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }

    //Fix
    @GetMapping("/{name}")
    public ApiResponse<Map<String, Object>> show_author_details(@PathVariable String name) {
        Map<String, Object> request = new HashMap<>();
        request.put("name", name);
        Map<String, Object> response = mioBook.show_author_details(request);
        return new ApiResponse<>((String) response.get("success"), (String) response.get("message"), response.get("data"));
    }
}