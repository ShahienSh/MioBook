package org.example.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;
    
    @ManyToOne
    @JoinColumn(name = "book_id")
    private Book book;
    
    private double price;
    
    private boolean isBorrowed;
    
    private Integer borrowDays;
    
    @Column(name = "purchase_time")
    private LocalDateTime purchaseTime;
    
    protected OrderItem() {
        // Required by JPA
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Order getOrder() {
        return order;
    }
    
    public void setOrder(Order order) {
        this.order = order;
    }
    
    public Book getBook() {
        return book;
    }
    
    public void setBook(Book book) {
        this.book = book;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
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
    
    public LocalDateTime getPurchaseTime() {
        return purchaseTime;
    }
    
    public void setPurchaseTime(LocalDateTime purchaseTime) {
        this.purchaseTime = purchaseTime;
    }
} 