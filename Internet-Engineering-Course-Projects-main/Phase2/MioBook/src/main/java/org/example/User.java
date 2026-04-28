package org.example;

import java.util.HashMap;
import java.util.Map;

public class User{
    private final String role;
    private final String username;
    private final String password;
    private final String email;
    private final Map<String, String> address;
    private int balance;

    public User(String role, String username, String password, String email, Map<String, String> address) {
        this.role = role;
        this.username = username;
        this.password = password;
        this.email = email;
        this.address = address;
        this.balance = 0;
    }

    public String getRole() {
        return role;
    }
    public String getUsername() {
        return username;
    }
    public String getPassword() {
        return password;
    }
    public String getEmail() {
        return email;
    }
    public Map<String, String> getAddress() {
        return address;
    }

    public int getBalance() {
        return balance;
    }
    public int add_credit(int credit) {
        balance = balance + credit;
        return balance;
    }

    public Map<String, Object> show_user_details(){
        Map<String, Object> details = new HashMap<>();

        details.put("username", username);
        details.put("role", role);
        details.put("email", email);
        details.put("address", address);
        details.put("balance", balance);

        return details;
    }
}
