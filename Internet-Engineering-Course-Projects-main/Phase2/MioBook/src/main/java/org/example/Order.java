package org.example;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Order {
    private final User user;
    private final List<Map<String, Object>> purchaseHistory;

    public Order(User user){
        this.user = user;
        this.purchaseHistory = new ArrayList<>();
    }

    public void add_order(Cart cart){
        Map<String, Object> orderDetails = new HashMap<>();
        orderDetails.put("items", new ArrayList<>(cart.getBooks())); // Deep copy of books
        orderDetails.put("totalCost", cart.total_price());
        orderDetails.put("purchaseDate", LocalDateTime.now());
        purchaseHistory.add(orderDetails);
    }

    public List<Map<String, Object>> show_purchase_history() {
        return new ArrayList<>(purchaseHistory); // Return a copy of the purchase history
    }
}