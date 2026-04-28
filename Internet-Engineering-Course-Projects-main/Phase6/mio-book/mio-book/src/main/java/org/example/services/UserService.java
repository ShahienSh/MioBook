package org.example.services;

import jakarta.transaction.Transactional;
import org.example.models.*;
import org.example.repositories.*;
import org.example.config.UserSessionContext;
import org.springframework.stereotype.Service;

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
    private final SessionService sessionService;
    private final Map<String, List<Borrow>> borrows = new HashMap<>();

    public UserService(UserRepository userRepository, WalletRepository walletRepository, 
                     AuthorRepository authorRepository, UserBookRepository userBookRepository,
                     OrderRepository orderRepository, SessionService sessionService) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.authorRepository = authorRepository;
        this.userBookRepository = userBookRepository;
        this.orderRepository = orderRepository;
        this.sessionService = sessionService;
    }
    
    public AuthorRepository getAuthorRepository() {
        return authorRepository;
    }

    @Transactional
    public String getLogged_in_user() {
        User user = getCurrentUser();
        return user != null ? user.getUsername() : null;
    }

    @Transactional
    public User getLoggedInUserObject() {
        return getCurrentUser();
    }

    // Helper method to get the current user from the session
    private User getCurrentUser() {
        // Get session ID from thread-local context
        String sessionId = UserSessionContext.getSessionId();
        if (sessionId == null) {
            return null;
        }
        
        // Get user from Redis session
        return sessionService.getUserFromSession(sessionId);
    }

    public Map<String, Object> show_logged_in_user() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User details retrieved successfully.");

        User user = getCurrentUser();
        if (user == null) {
            response.put("success", false);
            response.put("message", "User is not authenticated!");
            return response;
        }

        response.put("data", user.show_user_details());
        return response;
    }

    @Transactional
    public Map<String, Object> add_user(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User added successfully.");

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
        
        // Create a session for the new user
        String sessionId = sessionService.createSession(user);
        
        // Initialize collections for the new user
        borrows.put(username, new ArrayList<>());
        
        // Return session ID in the response
        Map<String, Object> data = new HashMap<>();
        data.put("user", user.show_user_details());
        data.put("token", sessionId);
        response.put("data", data);
        
        return response;
    }

    @Transactional
    public Map<String, Object> login(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Login successful.");

        String username = (String) com.get("username");
        String password = (String) com.get("password");

        User user = userRepository.findByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            response.put("success", false);
            response.put("message", "No user found with this username or password!");
            return response;
        }

        // Check if there's an existing session and invalidate it
        String existingSessionId = sessionService.getSessionIdByUsername(username);
        if (existingSessionId != null) {
            sessionService.invalidateSession(existingSessionId);
        }

        // Create a new session for this login
        String sessionId = sessionService.createSession(user);
        
        // Return session ID and user details
        Map<String, Object> data = new HashMap<>();
        data.put("user", user.show_user_details());
        data.put("token", sessionId);
        response.put("data", data);
        
        return response;
    }

    @Transactional
    public Map<String, Object> logout() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Logout successful.");

        String sessionId = UserSessionContext.getSessionId();
        if (sessionId == null) {
            response.put("success", false);
            response.put("message", "No user is logged in!");
            return response;
        }

        // Invalidate the session in Redis
        sessionService.invalidateSession(sessionId);
        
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
        response.put("success", true);
        response.put("message", "Credit added successfully.");

        System.out.println("=== ADD CREDIT REQUEST START ===");
        System.out.println("Request data: " + com);
        
        User user = getCurrentUser();
        System.out.println("Current user: " + (user != null ? user.getUsername() : "null"));
        
        if (user == null) {
            response.put("success", false);
            response.put("message", "You must login first!");
            return response;
        }

        if (!(user instanceof Customer)) {
            response.put("success", false);
            response.put("message", "Only customers can add credit!");
            return response;
        }

        double credit;
        // Handle both Integer and Double input types
        Object creditObj = com.get("credit");
        System.out.println("Credit object from request: " + creditObj + " (type: " + (creditObj != null ? creditObj.getClass().getName() : "null") + ")");
        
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
        
        System.out.println("Parsed credit amount: " + credit);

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
        
        // Get a fresh version of the user from the database to ensure latest state
        Customer customer = (Customer) userRepository.findByUsername(user.getUsername());
        Wallet wallet = customer.getWallet();
        
        // Ensure customer-wallet relationship is intact
        if (wallet.getCustomer() == null) {
            System.out.println("WARNING: Wallet has null customer reference - fixing");
            wallet.setCustomer(customer);
        }
        
        // Store current balance for logging
        double oldBalance = wallet.getBalance();
        System.out.println("Current wallet ID: " + wallet.getId());
        System.out.println("Current wallet balance before: " + oldBalance);
        
        // Add credit to wallet using the addCredit method
        System.out.println("About to add credit: " + credit);
        wallet.addCredit(credit);
        System.out.println("New wallet balance after addCredit: " + wallet.getBalance());
        
        // Log the balance change for debugging
        System.out.println("Wallet balance change: " + oldBalance + " + " + credit + " = " + wallet.getBalance());
        
        // First save the wallet directly
        walletRepository.save(wallet);
        
        // Then save the user to ensure the relationship is maintained
        userRepository.save(customer);
        
        // Verify the wallet balance after saving
        Customer savedCustomer = (Customer)userRepository.findByUsername(user.getUsername());
        Wallet savedWallet = savedCustomer.getWallet();
        System.out.println("Wallet balance after DB save: " + savedWallet.getBalance());
        
        response.put("data", Map.of("balance", savedWallet.getBalance()));
        System.out.println("=== ADD CREDIT REQUEST END ===");
        
        return response;
    }

    @Transactional
    public Map<String, Object> show_purchased_books(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User books retrieved successfully.");

        User user = getCurrentUser();
        if (user == null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = user.getUsername();

        if (!(user instanceof Customer)) {
            response.put("success", false);
            response.put("message", "Only customers can view books!");
            return response;
        }

        // Get all user books from UserBookRepository
        List<UserBook> allUserBooks = userBookRepository.findByUser(user);
        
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