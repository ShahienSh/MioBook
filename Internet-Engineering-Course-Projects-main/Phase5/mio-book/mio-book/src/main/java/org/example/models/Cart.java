package org.example.models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Cart {
    private User user;
    private List<Book> books = new ArrayList<>();
    private List<Borrow> borrows = new ArrayList<>();
    
    public Cart(User user) {
        this.user = user;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public List<Book> getBooks() {
        return books;
    }
    
    public void add_cart(Book book) {
        books.add(book);
    }
    
    public void add_cart(Borrow borrow) {
        books.add(borrow.getBook());
        borrows.add(borrow);
    }
    
    public void remove_cart(Book book) {
        books.remove(book);
        
        // Also remove any borrows for this book
        borrows.removeIf(borrow -> borrow.getBook().equals(book));
    }
    
    public void reset_cart() {
        books.clear();
        borrows.clear();
    }
    
    public int getAddress(Book book) {
        return books.indexOf(book);
    }
    
    public double total_price() {
        double total = 0;
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            boolean isBorrow = borrows.stream().anyMatch(borrow -> borrow.getBook().equals(book));
            
            if (isBorrow) {
                // Calculate borrow price (for example, a percentage of book price)
                Borrow borrow = borrows.stream()
                        .filter(b -> b.getBook().equals(book))
                        .findFirst()
                        .orElse(null);
                if (borrow != null) {
                    // Get days between start and end
                    long days = java.time.temporal.ChronoUnit.DAYS.between(borrow.getStart(), borrow.getEnd());
                    double borrowPrice = (days * 0.1) * book.getPrice();
                    total += borrowPrice;
                }
            } else {
                // Regular purchase price
                total += book.getPrice();
            }
        }
        return total;
    }
    
    public List<Map<String, Object>> show_cart() {
        List<Map<String, Object>> items = new ArrayList<>();
        for (Book book : books) {
            Map<String, Object> item = new HashMap<>();
            item.put("title", book.getTitle());
            item.put("author", book.getAuthor().getName());
            item.put("image", book.getImageCover());
            
            boolean isBorrow = borrows.stream().anyMatch(borrow -> borrow.getBook().equals(book));
            if (isBorrow) {
                Borrow borrow = borrows.stream()
                        .filter(b -> b.getBook().equals(book))
                        .findFirst()
                        .orElse(null);
                if (borrow != null) {
                    long days = java.time.temporal.ChronoUnit.DAYS.between(borrow.getStart(), borrow.getEnd());
                    double borrowPrice = (days * 0.1) * book.getPrice();
                    item.put("price", borrowPrice);
                    item.put("originalPrice", book.getPrice());
                    item.put("isBorrow", true);
                    item.put("days", days);
                }
            } else {
                item.put("price", (double) book.getPrice());
                item.put("isBorrow", false);
            }
            items.add(item);
        }
        return items;
    }
}
