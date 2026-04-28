package org.example.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "feedbacks", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "book_title"})
})
public class Feedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "book_title", referencedColumnName = "title", nullable = false)
    private Book book;

    @Min(1)
    @Max(5)
    @Column(nullable = false)
    private Integer rate;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @CreationTimestamp
    @Column(name = "date", nullable = false, updatable = false)
    private LocalDateTime date;

    // Constructors
    public Feedback() {}

    public Feedback(User user, Book book, Integer rate, String comment) {
        this.user = user;
        this.book = book;
        this.rate = rate;
        this.comment = comment;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public User getUser() { return user; }
    public Book getBook() { return book; }
    public Integer getRate() { return rate; }
    public String getComment() { return comment; }
    public LocalDateTime getDate() { return date; }

    public void setUser(User user) { this.user = user; }
    public void setBook(Book book) { this.book = book; }
    public void setRate(Integer rate) { this.rate = rate; }
    public void setComment(String comment) { this.comment = comment; }
}