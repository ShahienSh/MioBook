package org.example.services;

import jakarta.transaction.Transactional;
import org.example.models.Book;
import org.example.models.Order;
import org.example.models.OrderItem;
import org.example.models.User;
import org.example.models.UserBook;
import org.example.repositories.OrderRepository;
import org.example.repositories.UserBookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    
    private final OrderRepository orderRepository;
    private final UserBookRepository userBookRepository;
    
    @Autowired
    public OrderService(OrderRepository orderRepository, UserBookRepository userBookRepository) {
        this.orderRepository = orderRepository;
        this.userBookRepository = userBookRepository;
    }
    
    @Transactional
    public Order createOrder(User user) {
        Order order = new Order(user);
        return orderRepository.save(order);
    }
    
    @Transactional
    public List<Order> getUserOrders(User user) {
        return orderRepository.findByUser(user);
    }
    
    @Transactional
    public Map<String, Object> formatOrderHistory(User user) {
        List<Order> orders = getUserOrders(user);
        
        if (orders.isEmpty()) {
            return null;
        }
        
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> purchaseHistory = new ArrayList<>();
        
        for (Order order : orders) {
            // Group items by purchase time
            Map<LocalDateTime, List<OrderItem>> groupedItems = new HashMap<>();
            
            for (OrderItem item : order.getOrderItems()) {
                if (!groupedItems.containsKey(item.getPurchaseTime())) {
                    groupedItems.put(item.getPurchaseTime(), new ArrayList<>());
                }
                groupedItems.get(item.getPurchaseTime()).add(item);
            }
            
            // Format purchase data
            for (Map.Entry<LocalDateTime, List<OrderItem>> entry : groupedItems.entrySet()) {
                LocalDateTime purchaseTime = entry.getKey();
                List<OrderItem> items = entry.getValue();
                
                Map<String, Object> purchase = new HashMap<>();
                purchase.put("timestamp", purchaseTime);
                
                double subtotal = items.stream().mapToDouble(OrderItem::getPrice).sum();
                purchase.put("total", subtotal);
                
                List<Book> books = items.stream()
                    .map(OrderItem::getBook)
                    .toList();
                purchase.put("items", books);
                
                // Add cart info to show borrow status
                List<Map<String, Object>> showCartInfo = new ArrayList<>();
                for (OrderItem item : items) {
                    Book book = item.getBook();
                    // Check if this was a borrowed book by querying UserBook
                    UserBook userBook = userBookRepository.findByUserAndBook(user, book);
                    
                    Map<String, Object> cartItem = new HashMap<>();
                    cartItem.put("title", book.getTitle());
                    cartItem.put("isBorrowed", userBook != null && userBook.isBorrowed());
                    cartItem.put("finalPrice", item.getPrice());
                    
                    if (userBook != null && userBook.isBorrowed()) {
                        cartItem.put("borrowDays", userBook.getBorrowDays());
                    }
                    
                    showCartInfo.add(cartItem);
                }
                purchase.put("show_cart", showCartInfo);
                
                purchaseHistory.add(purchase);
            }
        }
        
        result.put("username", user.getUsername());
        result.put("purchaseHistory", purchaseHistory);
        
        return result;
    }
} 