package org.example.models;

import java.time.LocalDate;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "authors")
public class Author {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(name = "pen_name")
    private String penName;

    @Column(name = "nationality")
    private String nationality;

    @Column(name = "born")
    private LocalDate born;

    @Column(name = "died")
    private LocalDate died;

    @Column(name = "image_cover", columnDefinition = "MEDIUMTEXT") // یا length = 65535
    private String imageCover;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @JsonIgnore
    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL)
    private List<Book> books = new ArrayList<>();

    protected Author() {}

    public Author(String name, String penName, String nationality, LocalDate born, LocalDate died, String imageCover, User createdBy) {
        this.name = name;
        this.penName = penName;
        this.nationality = nationality;
        this.born = born;
        this.died = died;
        this.imageCover = imageCover;
        this.createdBy = createdBy;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPenName() {
        return penName;
    }

    public void setPenName(String penName) {
        this.penName = penName;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public LocalDate getBorn() {
        return born;
    }

    public void setBorn(LocalDate born) {
        this.born = born;
    }

    public LocalDate getDied() {
        return died;
    }

    public void setDied(LocalDate died) {
        this.died = died;
    }

    public String getImageCover() {
        return imageCover;
    }

    public void setImageCover(String imageCover) {
        this.imageCover = imageCover;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public List<Book> getBooks() {
        return books;
    }

    public Map<String, Object> show_author_details() {
        Map<String, Object> details = new HashMap<>();
        details.put("name", name);
        details.put("penName", penName);
        details.put("nationality", nationality);
        details.put("born", born != null ? born.toString() : null);
        details.put("died", died != null ? died.toString() : null);
        details.put("image", imageCover);
        
        List<Map<String, Object>> bookDetails = new ArrayList<>();
        for (Book book : books) {
            Map<String, Object> bookMap = new HashMap<>();
            bookMap.put("title", book.getTitle());
            bookMap.put("year", book.getYear());
            bookDetails.add(bookMap);
        }
        details.put("books", bookDetails);
        
        return details;
    }
}
