package models;

import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class Author {
    private final String name;
    private final String penName;
    private final String nationality;
    private final LocalDate born;
    private final LocalDate died;
    private final String imageCover;

    public Author(String name, String penName, String nationality, LocalDate born, LocalDate died, String imageCover){
        this.name = name;
        this.penName = penName;
        this.born = born;
        this.died = died;
        this.nationality = nationality;
        this.imageCover = imageCover;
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

    public Map<String, Object> show_author_details(){
        Map<String, Object> details = new HashMap<>();

        details.put("name", name);
        details.put("penName", penName);
        details.put("nationality", nationality);
        details.put("born", born);
        details.put("died", died);
        details.put("image", imageCover);
        return details;
    }
}
