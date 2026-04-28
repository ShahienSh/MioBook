package models;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class Book {
    private final String title;
    private final Author author;
    private final String publisher;
    private final int year;
    private final List<String> genres;
    private final int price; // Price in cents
    private final String synopsis;
    private final String content;
    private final String imageCover; // URL or file path to the book cover image
    private final LocalDateTime timestamp;
    private Integer buys;
    private Integer reviews;


    public Book(String title, Author author, String publisher, int year, List<String> genres, int price, String synopsis, String content, String imageCover) {
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.year = year;
        this.genres = genres;
        this.price = price;
        this.synopsis = synopsis;
        this.content = content;
        this.imageCover = imageCover;
        this.timestamp = LocalDateTime.now();
        this.buys = 0;
        this.reviews =0;
    }

    public Integer getBuys() {
        return buys;
    }
    public void upBuys(){
        buys = buys + 1;
    }
    public void upReview(){
        reviews = reviews + 1;
    }

    public Integer getReviews() {
        return reviews;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getTitle() {
        return title;
    }

    public Author getAuthor() {
        return author;
    }

    public String getPublisher() {
        return publisher;
    }

    public int getYear() {
        return year;
    }

    public List<String> getGenres() {
        return genres;
    }

    public int getPrice() {
        return price;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public String getContent() {
        return content;
    }

    public String getImageCover() {
        return imageCover;
    }

    public Map<String, Object> show_book_content(){
        Map<String, Object> data = new HashMap<>();
        data.put("title", title);
        data.put("content", content);
        data.put("author", author);
        return data;
    }

    public Map<String, Object> show_book_details(double averageRating) {
        Map<String, Object> details = new HashMap<>();
        details.put("title", title);
        details.put("author", author.getName());
        details.put("publisher", publisher);
        details.put("year", year);
        details.put("genres", genres);
        details.put("price", price);
        details.put("synopsis", synopsis);
        details.put("averageRating", averageRating);
        details.put("imageCover", imageCover);
        details.put("buys", buys);
        details.put("reviews", reviews);
        return details;
    }
}