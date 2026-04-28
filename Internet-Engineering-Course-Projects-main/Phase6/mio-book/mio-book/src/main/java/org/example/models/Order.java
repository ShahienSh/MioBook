package org.example.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    @Transient // This will be replaced with OrderItems
    private List<Map<String, Object>> purchases = new ArrayList<>();
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();
    
    protected Order() {
        // Required by JPA
    }
    
    public Order(User user) {
        this.user = user;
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
    
    public void add_order(Cart cart) {
        Map<String, Object> purchase = new HashMap<>();
        purchase.put("timestamp", LocalDateTime.now());
        purchase.put("total", cart.total_price());
        purchase.put("items", new ArrayList<>(cart.getBooks()));
        purchases.add(purchase);
        
        // Also store in OrderItems for database persistence
        LocalDateTime now = LocalDateTime.now();
        for (Book book : cart.getBooks()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(this);
            orderItem.setBook(book);
            orderItem.setPrice(book.getPrice());
            orderItem.setPurchaseTime(now);
            orderItems.add(orderItem);
        }
    }
    
    public List<Map<String, Object>> show_purchase_history() {
        return purchases;
    }
    
    public List<OrderItem> getOrderItems() {
        return orderItems;
    }
}