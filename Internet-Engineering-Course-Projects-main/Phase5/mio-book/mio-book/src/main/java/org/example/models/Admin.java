package org.example.models;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {
    
    protected Admin() {
        // Required by JPA
    }
    
    public Admin(String username, String password, String email, Address address) {
        super(username, password, email, address);
    }
}