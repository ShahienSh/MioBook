package models;

import java.time.LocalDate;
import jakarta.persistence.*;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "authors")
public class Author {
    @Id
    @Column(name = "name", nullable = false, unique = true)
    private  String name;

    @Column(name = "pen_name")
    private  String penName;

    @Column(name = "nationality")
    private  String nationality;

    @Column(name = "born")
    private  LocalDate born;

    @Column(name = "died")
    private  LocalDate died;

    @Column(name = "image_cover", columnDefinition = "MEDIUMTEXT") // یا length = 65535
    private String imageCover;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin; // کلید خارجی به جدول users (فقط Admin)

    protected Author() {}
    public Author(String name, String penName, String nationality, LocalDate born, LocalDate died, String imageCover, User admin) {
        this.name = name;
        this.penName = penName;
        this.nationality = nationality;
        this.born = born;
        this.died = died;
        this.imageCover = imageCover;
        this.admin = admin;
    }

    public String getName(){
        return name;
    }
    public String getPenName(){
        return penName;
    }
    public String getNationality() {
        return nationality;
    }
    public LocalDate getBorn(){
        return born;
    }
    public LocalDate getDied() {
        return died;
    }

    public String getImageCover() {
        return imageCover;
    }

    public User getAdmin() {
        return admin;
    }

    public Map<String, Object> show_author_details(){
        Map<String, Object> details = new HashMap<>();

        details.put("name", name);
        details.put("penName", penName);
        details.put("nationality", nationality);
        details.put("born", born);
        details.put("died", died);
        details.put("image", imageCover);
        details.put("addedBy", admin.getUsername());
        return details;
    }
}
