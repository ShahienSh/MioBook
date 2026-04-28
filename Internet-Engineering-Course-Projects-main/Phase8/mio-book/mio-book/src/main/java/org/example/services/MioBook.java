package org.example.services;

import jakarta.transaction.Transactional;
import org.example.models.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.example.repositories.*;


@Service
public class MioBook {
    private final UserRepository userRepository;
    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final GenreRepository genreRepository;
    private final UserBookRepository userBookRepository;
    private final OrderRepository orderRepository;
    private final WalletRepository walletRepository;
    // نگه‌داری داده‌ها تو HashMap برای بقیه موجودیت‌ها (مثل کد اصلی)
    private final Map<String, List<Borrow>> borrows = new HashMap<>();
    private final Map<String, List<Review>> comments = new HashMap<>();
    private final Map<String, Cart> carts = new HashMap<>();
    private final UserService userService;
    private final AuthorService authorService;
    private final BookService bookService;
    private final UserBookService userBookService;
    private final OrderService orderService;

    public MioBook(UserRepository userRepository, AuthorRepository authorRepository,
                   BookRepository bookRepository, GenreRepository genreRepository,
                   UserBookRepository userBookRepository, OrderRepository orderRepository,
                   WalletRepository walletRepository,
                   UserService userService, AuthorService authorService, BookService bookService,
                   UserBookService userBookService, OrderService orderService) {
        this.userRepository = userRepository;
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.genreRepository = genreRepository;
        this.userBookRepository = userBookRepository;
        this.orderRepository = orderRepository;
        this.walletRepository = walletRepository;
        this.userService = userService;
        this.authorService = authorService;
        this.bookService = bookService;
        this.userBookService = userBookService;
        this.orderService = orderService;
        
        // Share maps with services
        this.userService.setBorrowsMap(this.borrows);
        
        // Share maps with BookService
        this.bookService.setCommentsMap(this.comments);
    }

    public String getLogged_in_user() {
        User user = userService.getCurrentUser();
        return user != null ? user.getUsername() : null;
    }

    public Map<String, Object> show_book_averageRate(Book book) {
        return bookService.show_book_averageRate(book);
    }

    @Scheduled(fixedRate = 60 * 60 * 1000)
    public void checkAndRemoveExpiredBorrows() {
        LocalDateTime now = LocalDateTime.now();

        for (Map.Entry<String, List<Borrow>> entry : borrows.entrySet()) {
            String username = entry.getKey();
            List<Borrow> userBorrows = entry.getValue();

            for (Borrow borrow : userBorrows) {
                if (now.isAfter(borrow.getEnd())) {
                    // Remove the book from UserBook system instead
                    User user = userRepository.findByUsername(username);
                    if (user != null) {
                        UserBook userBook = userBookRepository.findByUserAndBook(user, borrow.getBook());
                        if (userBook != null) {
                            userBookRepository.delete(userBook);
                        }
                    }
                    entry.getValue().remove(borrow);
                }
            }
        }
    }

    //UserController
    @Transactional
    public Map<String, Object> show_purchased_books(Map<String, Object> com) {
        return userService.show_purchased_books(com);
    }
    @Transactional
    public Map<String, Object> add_credit(Map<String, Object> com) {
        return userService.add_credit(com);
    }
    @Transactional
    public Map<String, Object> show_user_details(Map<String, Object> com) {
        return userService.show_user_details(com);
    }
    @Transactional
    public Map<String, Object> logout() {
        ResponseEntity<?> response = userService.logout();
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        return body;
    }
    @Transactional
    public Map<String, Object> login(Map<String, Object> com) {
        String username = (String) com.get("username");
        String password = (String) com.get("password");
        ResponseEntity<?> response = userService.login(username, password);
        return (Map<String, Object>) response.getBody();
    }
    @Transactional
    public Map<String, Object> add_user(Map<String, Object> com) {
        return userService.add_user(com);
    }
    @Transactional
    public Map<String, Object> show_logged_in_user() {
        return userService.show_logged_in_user();
    }
    
    //AuthorController
    @Transactional
    public Map<String, Object> show_author_details(Map<String, Object> com) {
        return authorService.show_author_details(com);
    }
    @Transactional
    public Map<String, Object> add_author(Map<String, Object> com) {
        return authorService.add_author(com);
    }
    @Transactional
    public Map<String, Object> show_authors(Map<String, Object> com) {
        return authorService.show_authors(com);
    }

    //BookController
    @Transactional
    public Map<String, Object> add_review(Map<String, Object> com) {
        return bookService.add_review(com);
    }
    @Transactional
    public Map<String, Object> show_book_reviews(Map<String, Object> com) {
        return bookService.show_book_reviews(com);
    }
    @Transactional
    public Map<String, Object> show_book_content(Map<String, Object> com) {
        return bookService.show_book_content(com);
    }
    @Transactional
    public Map<String, Object> show_book_details(Map<String, Object> com) {
        return bookService.show_book_details(com);
    }
    @Transactional
    public Map<String, Object> add_book(Map<String, Object> com) {
        return bookService.add_book(com);
    }
    @Transactional
    public Map<String, Object> search_books(Map<String, Object> com) {
        return bookService.search_books(com);
    }
    
    //CartController
    @Transactional
    public Map<String, Object> add_cart(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Added book to cart.");

        if (userService.getCurrentUser()==null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        if (!(userService.getCurrentUser() instanceof Customer)) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        String username = userService.getCurrentUser().getUsername();
        User user = userService.getCurrentUser();
        
        // Initialize cart if it doesn't exist
        if (!carts.containsKey(username)) {
            carts.put(username, new Cart(userService.getCurrentUser()));
        }

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

        Cart cart = carts.get(username);
        if (cart.getBooks().size()==10) {
            response.put("success", false);
            response.put("message", "Carts should contain at most 10 books!");
            return response;
        }

        // Check if user already owns the book using UserBookRepository
        if (userBookRepository.existsByUserAndBook(user, book)) {
            response.put("success", false);
            response.put("message", "You can't add a book, you have already!");
            return response;
        }
        
        if (cart.getAddress(book)!=-1) {
            response.put("success", false);
            response.put("message", "You have already this book in your cart!");
            return response;
        }

        cart.add_cart(book);
        return response;
    }
    @Transactional
    public Map<String, Object> remove_cart(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Removed book from cart.");

        if (userService.getCurrentUser() == null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        if (!(userService.getCurrentUser() instanceof Customer)) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        String username = userService.getCurrentUser().getUsername();

        // Ensure cart exists
        if (!carts.containsKey(username)) {
            response.put("success", false);
            response.put("message", "This user doesn't have any active cart!");
            return response;
        }

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }
        
        Cart cart = carts.get(username);

        if (cart.getBooks().isEmpty()) {
            response.put("success", false);
            response.put("message", "This cart is empty!");
            return response;
        }

        int bookIndex = cart.getAddress(book);
        if (bookIndex == -1) {
            // Additional debug check - log book titles for comparison
            System.out.println("Requested to remove book: " + book.getTitle());
            for (Book cartBook : cart.getBooks()) {
                System.out.println("Cart contains: " + cartBook.getTitle() + " (ID: " + cartBook.getId() + ")");
            }
            
            response.put("success", false);
            response.put("message", "The selected cart doesn't have this specific book!");
            return response;
        }

        cart.remove_cart(book);
        return response;
    }
    @Transactional
    public Map<String, Object> borrow_book(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Added borrowed book to cart.");

        if (userService.getCurrentUser() == null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = userService.getCurrentUser().getUsername();
        User user = userService.getCurrentUser();

        if (!(userService.getCurrentUser() instanceof Customer)) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        // Initialize cart if it doesn't exist
        if (!carts.containsKey(username)) {
            carts.put(username, new Cart(userService.getCurrentUser()));
        }

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

        int days = (int) com.get("days");
        if (days > 9 || days < 1) {
            response.put("success", false);
            response.put("message", "Day value should be some integer between 1, 9!");
            return response;
        }

        if (!borrows.containsKey(username)) {
            borrows.put(username, new ArrayList<>());
        }

        Borrow borrow = new Borrow(userService.getCurrentUser(), book, days);
        Cart cart = carts.get(username);

        if (cart.getBooks().size() == 10) {
            response.put("success", false);
            response.put("message", "Carts should contain at most 10 books!");
            return response;
        }

        // Check if user already owns the book using UserBookRepository
        if (userBookRepository.existsByUserAndBook(user, book)) {
            response.put("success", false);
            response.put("message", "You can't add a book, you have already!");
            return response;
        }

        if (cart.getAddress(book) != -1) {
            response.put("success", false);
            response.put("message", "You have already this book in your cart!");
            return response;
        }

        borrows.get(username).add(borrow);
        cart.add_cart(borrow);
        return response;
    }
    @Transactional
    public Map<String, Object> show_cart(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Buy cart retrieved successfully.");

        if (userService.getCurrentUser() == null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        String username = userService.getCurrentUser().getUsername();
        if (!(userService.getCurrentUser() instanceof Customer)) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        // Initialize cart if it doesn't exist
        if (!carts.containsKey(username)) {
            carts.put(username, new Cart(userService.getCurrentUser()));
        }

        Cart cart = carts.get(username);
        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        data.put("totalCost", cart.total_price());

        List<Map<String, Object>> items = cart.show_cart();
        data.put("items", items);
        response.put("data", data);
        return response;
    }

    
    
    //OrderController
    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> purchase_cart(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Purchase completed successfully.");

        if (userService.getCurrentUser() == null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        if (!(userService.getCurrentUser() instanceof Customer)) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        String username = userService.getCurrentUser().getUsername();
        User user = userService.getCurrentUser();

        if (!carts.containsKey(username)) {
            response.put("success", false);
            response.put("message", "This user doesn't have any active cart!");
            return response;
        }

        Cart cart = carts.get(username);

        if (cart.getBooks().isEmpty()) {
            response.put("success", false);
            response.put("message", "Cart is empty!");
            return response;
        }

        Wallet wallet = ((Customer) userService.getCurrentUser()).getWallet();

        if (wallet.getBalance() < cart.total_price()) {
            response.put("success", false);
            response.put("message", "Not enough money in your pocket!");
            return response;
        }

        // Get a fresh version of the user from the database to ensure latest state
        Customer customer = (Customer) userRepository.findByUsername(user.getUsername());
        wallet = customer.getWallet();
        
        // Ensure customer-wallet relationship is intact
        if (wallet.getCustomer() == null) {
            System.out.println("WARNING: Wallet has null customer reference - fixing in purchase_cart");
            wallet.setCustomer(customer);
        }
        
        // Store current balance for logging
        double oldBalance = wallet.getBalance();
        double cartPrice = cart.total_price();
        
        // Deduct the total price from the wallet
        wallet.addCredit(-1 * cartPrice);
        
        // Log the balance change for debugging
        System.out.println("Purchase: Wallet balance: " + oldBalance + " - " + cartPrice + " = " + wallet.getBalance());
        
        // First save the wallet directly
        walletRepository.save(wallet);
        
        // Then save the user to ensure the relationship is maintained
        userRepository.save(customer);

        // Create a persistent order
        Order order = orderService.createOrder(user);
        
        // Add items to order (this will save to DB)
        order.add_order(cart);
        orderRepository.save(order);

        Map<String, Object> data = new HashMap<>();
        data.put("bookCount", cart.getBooks().size());
        data.put("totalCost", cart.total_price());
        data.put("date", LocalDateTime.now());
        
        // Create persistent UserBook entries for each book in the cart
        for (Book book : cart.getBooks()) {
            boolean isBorrowed = false;
            int borrowDays = 0;
            
            // Check if this book is being borrowed
            for (Borrow borrow : borrows.getOrDefault(username, new ArrayList<>())) {
                if (borrow.getBook().equals(book)) {
                    isBorrowed = true;
                    borrowDays = (int) java.time.temporal.ChronoUnit.DAYS.between(borrow.getStart(), borrow.getEnd());
                    // Create a borrowed book record
                    userBookService.borrowBook(user, book, borrowDays);
                    // Increment buys counter
                    userBookService.incrementBookBuys(book);
                    break;
                }
            }
            
            // If not borrowed, create a purchased book record and increment buys
            if (!isBorrowed) {
                userBookService.purchaseBook(user, book);
                // Increment the buys counter for purchased books
                userBookService.incrementBookBuys(book);
            }
        }
        
        carts.get(username).reset_cart();

        response.put("data", data);
        return response;
    }

    
    
    //OrderController
    public Map<String, Object> show_purchase_history(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Purchase history retrieved successfully.");

        if (userService.getCurrentUser() == null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        User user = userService.getCurrentUser();
        String username = user.getUsername();
        
        if (!(userService.getCurrentUser() instanceof Customer)) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        // Get purchase history from database
        Map<String, Object> historyData = orderService.formatOrderHistory(user);
        
        if (historyData == null) {
            response.put("success", false);
            response.put("message", "No purchase history found!(empty)");
            return response;
        }

        response.put("data", historyData);
        return response;
    }

    @Transactional
    public Map<String, Object> search_books_by_title(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        String title = (String) com.get("title");
    
        List<Map<String, Object>> matchedBooks = new ArrayList<>();
        for (Book book : bookRepository.findAll()) {
            if (book.getTitle().toLowerCase().contains(title.toLowerCase())) {
                matchedBooks.add(formatBook(book));
            }
        }
    
        response.put("success", true);
        response.put("message", "Books containing '" + title + "' in their title:");
        response.put("data", Map.of("search", title, "books", matchedBooks));
    
        return response;
    }
    @Transactional
    public Map<String, Object> search_books_by_author(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        String authorName = (String) com.get("name");
    
        List<Map<String, Object>> matchedBooks = new ArrayList<>();
        for (Book book : bookRepository.findAll()) {
            if (book.getAuthor().getName().toLowerCase().contains(authorName.toLowerCase())) {
                matchedBooks.add(formatBook(book));
            }
        }
    
        response.put("success", true);
        response.put("message", "Books by '" + authorName + "':");
        response.put("data", Map.of("search", authorName, "books", matchedBooks));
    
        return response;
    }
    @Transactional
    public Map<String, Object> search_books_by_genre(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        String genre = (String) com.get("genre");
    
        List<Map<String, Object>> matchedBooks = new ArrayList<>();
        for (Book book : bookRepository.findAll()) {
            if (book.getGenres().contains(genre)) {
                matchedBooks.add(formatBook(book));
            }
        }
    
        response.put("success", true);
        response.put("message", "Books in the '" + genre + "' genre:");
        response.put("data", Map.of("search", genre, "books", matchedBooks));
    
        return response;
    }
    @Transactional
    public Map<String, Object> search_books_by_year(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        int from = Integer.parseInt((String) com.get("from"));
        int to = Integer.parseInt((String) com.get("to"));

        if (from > to) {
            response.put("success", false);
            response.put("message", "Invalid year range: 'from' must be less than or equal to 'to'.");
            return response;
        }
    
        List<Map<String, Object>> matchedBooks = new ArrayList<>();
        for (Book book : bookRepository.findAll()) {
            int bookYear = book.getYear();
            if (bookYear >= from && bookYear <= to) {
                matchedBooks.add(formatBook(book));
            }
        }
    
        response.put("success", true);
        response.put("message", "Books published from " + from + " to " + to + ":");
        response.put("data", Map.of("search", from + "-" + to, "books", matchedBooks));
    
        return response;
    }
    


    private Map<String, Object> formatBook(Book book) {
        Map<String, Object> bookDetails = new HashMap<>();
        bookDetails.put("title", book.getTitle());
        bookDetails.put("author", book.getAuthor().getName());
        bookDetails.put("publisher", book.getPublisher());
        bookDetails.put("genres", book.getGenres().stream().map(Genre::getName).collect(Collectors.toList()));
        bookDetails.put("year", book.getYear());
        bookDetails.put("price", book.getPrice());
        bookDetails.put("synopsis", book.getSynopsis());
        bookDetails.put("image", book.getImageCover());
        bookDetails.put("average", show_book_averageRate(book).get("getAverageRating"));
        bookDetails.put("buys", book.getBuys());
        bookDetails.put("reviews", book.getReviews());
        return bookDetails;
    }
    
}