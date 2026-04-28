package org.example.models;

import java.time.LocalDateTime;

public class Borrow {
    private Long id;
    private User user;
    private Book book;
    private LocalDateTime start;
    private LocalDateTime end;
    
    public Borrow(User user, Book book, int days) {
        this.user = user;
        this.book = book;
        this.start = LocalDateTime.now();
        this.end = start.plusDays(days);
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Book getBook() {
        return book;
    }
    
    public void setBook(Book book) {
        this.book = book;
    }
    
    public LocalDateTime getStart() {
        return start;
    }
    
    public void setStart(LocalDateTime start) {
        this.start = start;
    }
    
    public LocalDateTime getEnd() {
        return end;
    }
    
    public void setEnd(LocalDateTime end) {
        this.end = end;
    }
}