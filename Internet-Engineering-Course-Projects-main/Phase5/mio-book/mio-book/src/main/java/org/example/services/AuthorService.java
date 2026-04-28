package org.example.services;

import jakarta.transaction.Transactional;
import org.example.models.Admin;
import org.example.models.Author;
import org.example.models.User;
import org.example.repositories.AuthorRepository;
import org.example.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AuthorService {
    private static final Logger logger = LoggerFactory.getLogger(AuthorService.class);
    
    private final AuthorRepository authorRepository;
    private final UserService userService;
    
    @Autowired
    public AuthorService(AuthorRepository authorRepository, UserService userService) {
        this.authorRepository = authorRepository;
        this.userService = userService;
    }
    
    @Transactional
    public Map<String, Object> show_authors(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Authors retrieved successfully.");

        List<Map<String, Object>> authorList = new ArrayList<>();
        for (Author author : authorRepository.findAll()) {
            authorList.add(author.show_author_details());
        }

        // Pagination
        int page = com.containsKey("page") ? Integer.parseInt((String) com.get("page")) : 1;
        int limit = com.containsKey("limit") ? Integer.parseInt((String) com.get("limit")) : 10;

        int totalItems = authorList.size();
        int totalPages = (int) Math.ceil((double) totalItems / limit);
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, totalItems);

        List<Map<String, Object>> paginatedAuthors = authorList.subList(start, end);

        Map<String, Object> data = new HashMap<>();
        data.put("authors", paginatedAuthors);
        data.put("totalItems", totalItems);
        data.put("totalPages", totalPages);
        data.put("currentPage", page);
        data.put("itemsPerPage", limit);

        response.put("data", data);
        return response;
    }

    @Transactional
    public Map<String, Object> add_author(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Author added successfully.");

        if (userService.getLoggedInUserObject() == null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        if (!(userService.getLoggedInUserObject() instanceof Admin)) {
            response.put("success", false);
            response.put("message", "User should be admin!");
            return response;
        }

        String name = (String) com.get("name");
        if (authorRepository.findByName(name) != null) {
            response.put("success", false);
            response.put("message", "Author name is already taken!");
            return response;
        }

        String penName = (String) com.get("penName");
        String nationality = (String) com.get("nationality");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate born = LocalDate.parse((String) com.get("born"), formatter);
        LocalDate died = null;
        if (com.get("died") != null) {
            died = LocalDate.parse((String) com.get("died"), formatter);
        }
        String image = "http://localhost:5173/src/assets/images/book-image.png";
        if (com.containsKey("image")) {
            image = (String) com.get("image");
        }

        Author author = new Author(name, penName, nationality, born, died, image, userService.getLoggedInUserObject());
        authorRepository.save(author);
        return response;
    }

    @Transactional
    public Map<String, Object> show_author_details(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Author details retrieved successfully");

        String name = (String) com.get("name");
        Author author = authorRepository.findByName(name);
        if (author == null) {
            response.put("success", false);
            response.put("message", "Author doesn't exist!");
            return response;
        }
        Map<String, Object> data = author.show_author_details();

        response.put("data", data);
        return response;
    }
} 