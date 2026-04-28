package org.example.models;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String title;

    @ManyToOne
    @JoinColumn(name = "author_id", referencedColumnName = "id", nullable = false)
    private Author author;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    private String publisher;

    private int year;

    @JsonIgnore
    @ManyToMany
    @JoinTable(
            name = "book_genres",
            joinColumns = @JoinColumn(name = "book_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id", referencedColumnName = "id")
    )
    private List<Genre> genres = new ArrayList<>();

    private double price;

    @Column(columnDefinition = "TEXT")
    private String synopsis;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String imageCover;

    private int buys = 0;

    private int reviews = 0;

    private LocalDateTime timestamp = LocalDateTime.now();

    protected Book() {
        // Required by JPA
    }

    public Book(String title, Author author, User createdBy, String publisher, int year, List<Genre> genres,
                double price, String synopsis, String content, String imageCover) {
        this.title = title;
        this.author = author;
        this.createdBy = createdBy;
        this.publisher = publisher;
        this.year = year;
        this.genres = genres;
        this.price = price;
        this.synopsis = synopsis;
        this.content = content;
        this.imageCover = imageCover;
    }

    public Long getId() {
        return id;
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

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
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

    public int getBuys() {
        return buys;
    }

    public void setBuys(int buys) {
        this.buys = buys;
    }

    public int getReviews() {
        return reviews;
    }

    public void setReviews(int reviews) {
        this.reviews = reviews;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void upReview() {
        this.reviews++;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return Objects.equals(id, book.id) || Objects.equals(title, book.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title);
    }
}