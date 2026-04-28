package org.example.models;

import jakarta.persistence.*;

import java.util.Map;

@Entity
@DiscriminatorValue("CUSTOMER")
public class Customer extends User {
    @OneToOne(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Wallet wallet;

    // Constructors
    protected Customer() {
        // Required by JPA
    }

    public Customer(String username, String password, String email, Address address) {
        super(username, password, email, address);
        this.wallet = new Wallet(this, 0);
    }

    // Getters and Setters
    public Wallet getWallet() {
        return wallet;
    }

    public void setWallet(Wallet wallet) {
        if (this.wallet != wallet) {
            this.wallet = wallet;
            if (wallet != null && wallet.getCustomer() != this) {
                wallet.setCustomer(this);
            }
        }
    }

    @Override
    public Map<String, Object> show_user_details() {
        Map<String, Object> details = super.show_user_details();
        if (wallet != null) {
            details.put("balance", wallet.getBalance());
        }
        return details;
    }
}