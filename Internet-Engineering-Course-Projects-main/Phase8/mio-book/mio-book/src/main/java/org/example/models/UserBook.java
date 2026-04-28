package org.example.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_books")
public class UserBook {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "book_id")
    private Book book;
    
    @Column(nullable = false)
    private boolean isBorrowed;
    
    private Integer borrowDays;
    
    private LocalDateTime borrowStartDate;
    
    private LocalDateTime borrowEndDate;
    
    // Required by JPA
    protected UserBook() {}
    
    // Constructor for purchased books
    public UserBook(User user, Book book) {
        this.user = user;
        this.book = book;
        this.isBorrowed = false;
    }
    
    // Constructor for borrowed books
    public UserBook(User user, Book book, int borrowDays, LocalDateTime startDate) {
        this.user = user;
        this.book = book;
        this.isBorrowed = true;
        this.borrowDays = borrowDays;
        this.borrowStartDate = startDate;
        this.borrowEndDate = startDate.plusDays(borrowDays);
    }
    
    public Long getId() {
        return id;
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
    
    public boolean isBorrowed() {
        return isBorrowed;
    }
    
    public void setBorrowed(boolean borrowed) {
        isBorrowed = borrowed;
    }
    
    public Integer getBorrowDays() {
        return borrowDays;
    }
    
    public void setBorrowDays(Integer borrowDays) {
        this.borrowDays = borrowDays;
    }
    
    public LocalDateTime getBorrowStartDate() {
        return borrowStartDate;
    }
    
    public void setBorrowStartDate(LocalDateTime borrowStartDate) {
        this.borrowStartDate = borrowStartDate;
    }
    
    public LocalDateTime getBorrowEndDate() {
        return borrowEndDate;
    }
    
    public void setBorrowEndDate(LocalDateTime borrowEndDate) {
        this.borrowEndDate = borrowEndDate;
    }
    
    public boolean isActive() {
        if (!isBorrowed) {
            return true; // Purchased books are always active
        }
        return borrowEndDate != null && LocalDateTime.now().isBefore(borrowEndDate);
    }
} 