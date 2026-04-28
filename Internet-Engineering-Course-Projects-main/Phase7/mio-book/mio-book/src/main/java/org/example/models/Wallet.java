package org.example.models;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    private double balance;
    
    protected Wallet() {
        // Required by JPA
    }
    
    public Wallet(Customer customer, int balance) {
        this.customer = customer;
        this.balance = balance;
    }
    
    public Long getId() {
        return id;
    }
    
    public Customer getCustomer() {
        return customer;
    }
    
    public void setCustomer(Customer customer) {
        this.customer = customer;
        if (customer != null && customer.getWallet() != this) {
            customer.setWallet(this);
        }
    }
    
    public double getBalance() {
        return balance;
    }
    
    public void setBalance(double balance) {
        System.out.println("Wallet ID " + id + " - setBalance called with amount: " + balance);
        this.balance = balance;
    }
    
    public void addCredit(double amount) {
        System.out.println("Wallet ID " + id + " - addCredit called with amount: " + amount);
        System.out.println("Wallet ID " + id + " - balance before: " + this.balance);
        double oldBalance = this.balance;
        this.balance += amount;
        System.out.println("Wallet ID " + id + " - balance after: " + this.balance);
        System.out.println("Wallet ID " + id + " - calculation: " + oldBalance + " + " + amount + " = " + this.balance);
    }
    
    @PreUpdate
    @PrePersist
    private void validateWallet() {
        if (customer == null) {
            throw new IllegalStateException("Wallet must be associated with a customer");
        }
    }
}