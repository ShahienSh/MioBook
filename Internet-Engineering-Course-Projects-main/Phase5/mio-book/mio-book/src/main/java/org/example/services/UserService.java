package org.example.services;

import jakarta.transaction.Transactional;
import org.example.models.*;
import org.springframework.stereotype.Service;
import org.example.repositories.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final AuthorRepository authorRepository;
    private final UserBookRepository userBookRepository;
    private final OrderRepository orderRepository;
    private User logged_in_user = null;
    private final Map<String, List<Borrow>> borrows = new HashMap<>();

    // Constructor injection works without @Autowired when there's only one constructor
    public UserService(UserRepository userRepository, WalletRepository walletRepository, 
                     AuthorRepository authorRepository, UserBookRepository userBookRepository,
                     OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.authorRepository = authorRepository;
        this.userBookRepository = userBookRepository;
        this.orderRepository = orderRepository;
    }
    
    public AuthorRepository getAuthorRepository() {
        return authorRepository;
    }

    @Transactional
    public String getLogged_in_user() {
        if (logged_in_user != null) return logged_in_user.getUsername();
        return "null";
    }

    @Transactional
    public User getLoggedInUserObject() {
        return logged_in_user;
    }

    @Transactional
    public void setLoggedInUser(User user) {
        this.logged_in_user = user;
    }

    
    public Map<String, Object> show_logged_in_user() {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "User is authenticated.");

        if (logged_in_user == null) {
            response.put("success", false);
            response.put("message", "User is not authenticated!");
        } else {
            response.put("data", logged_in_user.getUsername());
        }
        return response;
    }

    @Transactional
    public Map<String, Object> add_user(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "User added successfully.");

        if (logged_in_user != null) {
            response.put("success", false);
            response.put("message", "You have to logout first!");
            return response;
        }

        String role = (String) com.get("role");
        if (!"admin".equals(role) && !"customer".equals(role)) {
            response.put("success", false);
            response.put("message", "We only support customer and admin users!");
            return response;
        }

        String username = (String) com.get("username");
        if (userRepository.findByUsername(username) != null) {
            response.put("success", false);
            response.put("message", "Username is already taken!");
            return response;
        }

        if (!Pattern.matches("^[a-zA-Z0-9_-]+$", username)) {
            response.put("success", false);
            response.put("message", "Username should only contain numbers, _, - and English letters!");
            return response;
        }

        String password = (String) com.get("password");
        if (password.length() < 4) {
            response.put("success", false);
            response.put("message", "Password is too short!");
            return response;
        }

        String email = (String) com.get("email");
        if (userRepository.findByEmail(email) != null) {
            response.put("success", false);
            response.put("message", "Email is already taken!");
            return response;
        }

        if (!Pattern.matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", email)) {
            response.put("success", false);
            response.put("message", "Email is not in a standard format!");
            return response;
        }

        @SuppressWarnings("unchecked")
        Map<String, String> addressData = (Map<String, String>) com.get("address");
        if (addressData.get("country") == null || addressData.get("city") == null) {
            response.put("success", false);
            response.put("message", "Address should contain country and city details!");
            return response;
        }

        Address address = new Address(addressData.get("country"), addressData.get("city"));
        User user;
        if ("admin".equals(role)) {
            user = new Admin(username, password, email, address);
        } else {
            user = new Customer(username, password, email, address);
            // Ensure Wallet is persisted for Customer
            Customer customer = (Customer) user;
            Wallet wallet = customer.getWallet();
            if (wallet == null) {
                wallet = new Wallet(customer, 0);
                customer.setWallet(wallet);
                wallet.setCustomer(customer);
            }
            walletRepository.save(wallet); // Explicitly save Wallet
        }
        userRepository.save(user);
        logged_in_user = user;
        
        // Initialize collections for the new user
        borrows.put(username, new ArrayList<>());
        
        return response;
    }

    @Transactional
    public Map<String, Object> login(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Login successful.");

        if (logged_in_user != null) {
            response.put("success", false);
            response.put("message", "Another user is already logged in!");
            return response;
        }

        String username = (String) com.get("username");
        String password = (String) com.get("password");

        User user = userRepository.findByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            response.put("success", false);
            response.put("message", "No user found with this username or password!");
            return response;
        }

        logged_in_user = user;
        response.put("data", user.show_user_details());
        return response;
    }

    @Transactional
    public Map<String, Object> logout() {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Logout successful.");

        if (logged_in_user == null) {
            response.put("success", false);
            response.put("message", "No user is logged in!");
            return response;
        }

        logged_in_user = null;
        return response;
    }

    @Transactional
    public Map<String, Object> show_user_details(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User details retrieved successfully.");

        String username = (String) com.get("username");
        User user = userRepository.findByUsername(username);
        if (user == null) {
            response.put("success", false);
            response.put("message", "User doesn't exist!");
            return response;
        }

        response.put("data", user.show_user_details());
        return response;
    }

    @Transactional
    public Map<String, Object> add_credit(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Credit added successfully.");

        if (logged_in_user == null) {
            response.put("success", false);
            response.put("message", "You must login first!");
            return response;
        }

        if (!(logged_in_user instanceof Customer)) {
            response.put("success", false);
            response.put("message", "Only customers can add credit!");
            return response;
        }

        double credit;
        // Handle both Integer and Double input types
        Object creditObj = com.get("credit");
        if (creditObj instanceof Integer) {
            credit = ((Integer) creditObj).doubleValue();
        } else if (creditObj instanceof Double) {
            credit = (Double) creditObj;
        } else {
            try {
                credit = Double.parseDouble(creditObj.toString());
            } catch (Exception e) {
                response.put("success", false);
                response.put("message", "Invalid credit format!");
                return response;
            }
        }

        if (credit <= 0) {
            response.put("success", false);
            response.put("message", "Credit must be a positive number!");
            return response;
        }
        if (credit < 10){
            response.put("success", false);
            response.put("message", "Credit should be at least 1000 cents!");
            return response;
        }
        Wallet wallet = ((Customer) logged_in_user).getWallet();

        wallet.addCredit(credit);
        userRepository.save(logged_in_user);
        response.put("data", Map.of("balance", wallet.getBalance()));
        return response;
    }

    @Transactional
    public Map<String, Object> show_purchased_books(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "User books retrieved successfully.");

        if (logged_in_user == null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = logged_in_user.getUsername();

        if (!(logged_in_user instanceof Customer)) {
            response.put("success", false);
            response.put("message", "Only customers can view books!");
            return response;
        }

        // Get all user books from UserBookRepository
        List<UserBook> allUserBooks = userBookRepository.findByUser(logged_in_user);
        
        if (allUserBooks.isEmpty()) {
            response.put("success", false);
            response.put("message", "No books found!");
            return response;
        }
        
        List<Map<String, Object>> userBooks = new ArrayList<>();
        
        for (UserBook userBook : allUserBooks) {
            Book book = userBook.getBook();
            
            Map<String, Object> bookDetails = new HashMap<>();
            bookDetails.put("title", book.getTitle());
            bookDetails.put("author", book.getAuthor().getName());
            bookDetails.put("publisher", book.getPublisher());
            bookDetails.put("category", book.getGenres().stream().map(Genre::getName).collect(java.util.stream.Collectors.toList()));
            bookDetails.put("year", book.getYear());
            bookDetails.put("price", book.getPrice());
            bookDetails.put("isBorrowed", userBook.isBorrowed());
            bookDetails.put("image", book.getImageCover());
            
            // Add additional info for borrowed books
            if (userBook.isBorrowed()) {
                bookDetails.put("borrowDays", userBook.getBorrowDays());
                bookDetails.put("startDate", userBook.getBorrowStartDate());
                bookDetails.put("endDate", userBook.getBorrowEndDate());
                bookDetails.put("isActive", userBook.isActive());
            }
            
            userBooks.add(bookDetails);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        data.put("books", userBooks);
        response.put("data", data);
        
        return response;
    }

    @Transactional
    public void setBorrowsMap(Map<String, List<Borrow>> borrows) {
        this.borrows.clear();
        this.borrows.putAll(borrows);
    }
} 