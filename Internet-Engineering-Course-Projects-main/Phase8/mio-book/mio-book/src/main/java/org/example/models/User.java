package org.example.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "user_type")
public abstract class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String salt;

    @Column(unique = true, nullable = false)
    private String email;

    @JsonIgnore
    @OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL)
    private List<Author> authors = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    private Address address;

    protected User() {
        // Required by JPA
    }

    public User(String username, String password, String email, Address address) {
        this.username = username;
        this.salt = org.example.utils.PasswordUtils.generateSalt();
        this.password = org.example.utils.PasswordUtils.hashPassword(password, this.salt);
        this.email = email;
        this.address = address;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.salt = org.example.utils.PasswordUtils.generateSalt();
        this.password = org.example.utils.PasswordUtils.hashPassword(password, this.salt);
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public String getRole(){
        return this instanceof Admin ? "admin" : "customer";
    }

    public List<Author> getAuthors() {
        return authors;
    }

    public Map<String, Object> show_user_details() {
        Map<String, Object> details = new HashMap<>();
        details.put("username", username);
        details.put("role", this instanceof Admin ? "admin" : "customer");
        details.put("email", email);
        
        if (address != null) {
            Map<String, String> addressDetails = new HashMap<>();
            addressDetails.put("country", address.getCountry());
            addressDetails.put("city", address.getCity());
            details.put("address", addressDetails);
        } else {
            details.put("address", null);
        }
        
        return details;
    }
}