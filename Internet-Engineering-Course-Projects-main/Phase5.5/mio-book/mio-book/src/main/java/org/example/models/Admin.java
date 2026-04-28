package models;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("admin")
public class Admin extends User {
    public Admin() {}
    public Admin(String username, String password, String email, Address address) {
        super(username, password, email, address);
    }
}