package models;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Entity
@Table(name = "books")
public class Book {
    @Id
    @Column(name = "title", nullable = false, unique = true)
    private  String title;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "author_id", nullable = false)
    private  Author author;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin;

    @Column(name = "publisher", nullable = false)
    private  String publisher;

    @Column(name = "year", nullable = false)
    private  int year;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "book_genres",
            joinColumns = @JoinColumn(name = "book_title"),
            inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    private List<Genre> genres = new ArrayList<>();

    @Column(name = "price", nullable = false)
    private  int price; // Price in cents

    @Column(name = "synopsis", length = 1000)
    private  String synopsis;

    @Column(name = "content", columnDefinition = "TEXT")
    private  String content;

    @Column(name = "image_cover", columnDefinition = "TEXT")
    private  String imageCover; // URL or file path to the book cover image

    @Column(name = "timestamp", nullable = false)
    private  LocalDateTime timestamp;

    @Column(name = "buys")
    private Integer buys;

    @Column(name = "reviews")
    private Integer reviews;

    public Book(){
    }

    public Book(String title, Author author, User admin, String publisher, int year, List<Genre> genres,
                int price, String synopsis, String content, String imageCover) {
        this.title = title;
        this.author = author;
        this.admin = admin;
        this.publisher = publisher;
        this.year = year;
        this.genres = genres;
        this.price = price;
        this.synopsis = synopsis;
        this.content = content;
        this.imageCover = imageCover;
        this.timestamp = LocalDateTime.now();
        this.buys = 0;
        this.reviews = 0;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Author getAuthor() {
        return author;
    }

    public void setAuthor(Author author) {
        this.author = author;
    }

    public User getAdmin() {
        return admin;
    }

    public void setAdmin(User admin) {
        this.admin = admin;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public List<Genre> getGenres() {
        return genres;
    }

    public void setGenres(List<Genre> genres) {
        this.genres = genres;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImageCover() {
        return imageCover;
    }

    public void setImageCover(String imageCover) {
        this.imageCover = imageCover;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getBuys() {
        return buys;
    }

    public void setBuys(Integer buys) {
        this.buys = buys;
    }

    public void upBuys() {
        this.buys = this.buys + 1;
    }

    public Integer getReviews() {
        return reviews;
    }

    public void setReviews(Integer reviews) {
        this.reviews = reviews;
    }

    public void upReview() {
        this.reviews = this.reviews + 1;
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
        details.put("genres", genres.stream().map(Genre::getName).collect(Collectors.toList()));
        details.put("price", price);
        details.put("synopsis", synopsis);
        details.put("averageRating", averageRating);
        details.put("imageCover", imageCover);
        details.put("buys", buys);
        details.put("reviews", reviews);
        return details;
    }
}