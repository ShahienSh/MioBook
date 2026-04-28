package org.example.models;

import jakarta.persistence.*;

@Entity
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "customer_id")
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
    }
    
    public double getBalance() {
        return balance;
    }
    
    public void setBalance(double balance) {
        this.balance = balance;
    }
    
    public void addCredit(double amount) {
        this.balance += amount;
    }
}