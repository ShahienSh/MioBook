package models;

import java.util.ArrayList;
import java.util.List;

public class OwnerBook {
    private final User user;
    private final List<Book> books;

    public OwnerBook(User user){
        this.user = user;
        this.books = new ArrayList<>();
    }

    public void addBook(Book book){
        books.add(book);
    }
    public void addCart(Cart cart){
        for (Book i: cart.getBooks()){
            addBook(i);
            i.upBuys();
        }
    }
    public void removeBook(Book book){
        books.remove(book);
    }
    public boolean isExist(Book book){
        return books.contains(book);
    }

    public List<Book> getBooks() {
        return books;
    }
}
