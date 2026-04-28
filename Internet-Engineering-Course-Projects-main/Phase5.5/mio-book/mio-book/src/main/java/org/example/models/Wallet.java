package models;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.persistence.*;

@Entity
@Table(name = "wallets")
public class Wallet {
    private static final Logger logger = LoggerFactory.getLogger(Wallet.class); // Add logger field

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id; // ID is a String

    @OneToOne
    @JoinColumn(name = "customer_id", referencedColumnName = "id")
    private Customer customer;

    private int balance;

    // Constructors
    public Wallet() {}

    public Wallet(Customer customer, int balance) {
        this.customer = customer;
        this.balance = balance;
        logger.info("Created Wallet for customer: {}", customer != null ? customer.getUsername() : "null");
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
        logger.info("Set customer for wallet: {}", customer != null ? customer.getUsername() : "null");
    }

    public int getBalance() {
        return balance;
    }

    public void setBalance(int balance) {
        this.balance = balance;
    }

    // Helper method to add credit
    public void addCredit(int amount) {
        if (amount < 0 && Math.abs(amount) > balance) {
            throw new IllegalArgumentException("Cannot deduct more than available balance");
        }
        this.balance += amount;
        logger.info("Added credit: {} to wallet, new balance: {}", amount, balance);
    }
}