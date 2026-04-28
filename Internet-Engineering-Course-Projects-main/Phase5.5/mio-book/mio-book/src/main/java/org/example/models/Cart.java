package models;

import org.hibernate.Hibernate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Cart {
    private final User user;
    private List<Book> books;
    private Map<Book, Integer> prices;
    private final Map<Book, Boolean> isBorrowed;
    private final Map<Book, Integer> borrowdays;

    public Cart(User user){
        this.user = user;
        this.borrowdays = new HashMap<>();
        this.books = new ArrayList<>();
        this.prices = new HashMap<>();
        this.isBorrowed = new HashMap<>();
    }

    public User getUser() {
        return user;
    }
    public List<Book> getBooks() {
        return books;
    }

    public int total_price(){
        int sum=0;
        for (Book book : books) {
            sum = sum + prices.get(book);
        }
        return sum;
    }
    public List<Book> add_cart(Book book){
        books.add(book);
        prices.put(book, book.getPrice());
        isBorrowed.put(book, false);
        borrowdays.put(book, 0);
        return books;
    }
    public List<Book> add_cart(Borrow borrow){
        books.add(borrow.getBook());
        prices.put(borrow.getBook(), borrow.getPrice());
        borrowdays.put(borrow.getBook(), borrow.getDays());
        isBorrowed.put(borrow.getBook(), true);
        return books;
    }
    public int getAddress(Book book){
        int address = -1;
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).equals(book)) {
                address = i;
                break;
            }
        }
        return address;
    }
    public void remove_cart(Book book){
        int address = getAddress(book);
        if (address != -1) {
            books.remove(address);
            prices.remove(book);
        }
    }

    public void reset_cart(){
        books = new ArrayList<>();
        prices = new HashMap<>();
    }


    public List<Map<String, Object>> show_cart(){
        List<Map<String, Object>> items = new ArrayList<>();
        for (Book i: books){
            Hibernate.initialize(i.getGenres());
            Map<String, Object> item = new HashMap<>();
            item.put("title", i.getTitle());
            item.put("author", i.getAuthor().getName());
            item.put("publisher", i.getPublisher());
            item.put("genres", i.getGenres().stream().map(Genre::getName).collect(Collectors.toList()));
            item.put("year", i.getYear());
            item.put("price", i.getPrice());
            item.put("isBorrowed", isBorrowed.get(i));
            item.put("image", i.getImageCover());
            item.put("finalPrice", prices.get(i));
            if (isBorrowed.get(i)){
                item.put("borrowDays", borrowdays.get(i));
            }
            items.add(item);
        }
        return items;
    }

}
