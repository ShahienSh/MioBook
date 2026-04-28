package models;

import jakarta.persistence.*;

import java.util.Map;

@Entity
@DiscriminatorValue("customer")
public class Customer extends User {
    @OneToOne(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Wallet wallet;

    // Constructors
    public Customer() {}

    public Customer(String username, String password, String email, Address address) {
        super(username, password, email, address);
        this.wallet = new Wallet(this, 0); // Initialize wallet
        this.wallet.setCustomer(this); // Ensure bidirectional relationship
    }

    // Getters and Setters
    public Wallet getWallet() {
        return wallet;
    }

    public void setWallet(Wallet wallet) {
        this.wallet = wallet;
        if (wallet != null && wallet.getCustomer() != this) {
            wallet.setCustomer(this); // Maintain bidirectional consistency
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