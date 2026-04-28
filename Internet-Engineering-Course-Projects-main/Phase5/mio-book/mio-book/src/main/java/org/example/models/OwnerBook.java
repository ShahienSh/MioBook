package org.example.models;

import java.util.ArrayList;
import java.util.List;

public class OwnerBook {
    private User user;
    private List<Book> books = new ArrayList<>();
    
    public OwnerBook(User user) {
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
    
    public void addBook(Book book) {
        if (!isExist(book)) {
            books.add(book);
        }
    }
    
    public void removeBook(Book book) {
        books.remove(book);
    }
    
    public boolean isExist(Book book) {
        return books.contains(book);
    }
    
    public void addCart(Cart cart) {
        for (Book book : cart.getBooks()) {
            addBook(book);
        }
    }
}
