package org.example.models;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class Review {
    private final User user;
    private final Book book;
    private final int rate;
    private final String comment;
    private final LocalDateTime date;

    public Review(User user, Book book, int rate, String comment){
        this.user = user;
        this.book = book;
        this.rate = rate;
        this.comment = comment;
        this.date = LocalDateTime.now();
    }

    public User getUser() {
        return user;
    }

    public Book getBook() {
        return book;
    }

    public int getRate() {
        return rate;
    }

    public Map<String, Object> show_book_review(){
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("rate", rate);
        data.put("comment", comment);
        return data;
    }
}
