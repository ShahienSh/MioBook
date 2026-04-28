package org.example.services;

import jakarta.transaction.Transactional;
import org.example.models.Book;
import org.example.models.User;
import org.example.models.UserBook;
import org.example.repositories.BookRepository;
import org.example.repositories.UserBookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserBookService {
    private static final Logger logger = LoggerFactory.getLogger(UserBookService.class);
    
    private final UserBookRepository userBookRepository;
    private final UserService userService;
    private final BookRepository bookRepository;
    
    @Autowired
    public UserBookService(UserBookRepository userBookRepository, UserService userService, BookRepository bookRepository) {
        this.userBookRepository = userBookRepository;
        this.userService = userService;
        this.bookRepository = bookRepository;
    }
    
    public UserBookRepository getUserBookRepository() {
        return this.userBookRepository;
    }
    
    @Transactional
    public UserBook purchaseBook(User user, Book book) {
        if (userBookRepository.existsByUserAndBook(user, book)) {
            logger.info("User {} already owns book {}", user.getUsername(), book.getTitle());
            return userBookRepository.findByUserAndBook(user, book);
        }
        
        UserBook userBook = new UserBook(user, book);
        return userBookRepository.save(userBook);
    }
    
    @Transactional
    public UserBook borrowBook(User user, Book book, int days) {
        if (userBookRepository.existsByUserAndBook(user, book)) {
            logger.info("User {} already owns or borrowed book {}", user.getUsername(), book.getTitle());
            return userBookRepository.findByUserAndBook(user, book);
        }
        
        UserBook userBook = new UserBook(user, book, days, LocalDateTime.now());
        return userBookRepository.save(userBook);
    }
    
    @Transactional
    public List<UserBook> getUserBooks(User user) {
        return userBookRepository.findByUser(user);
    }
    
    @Transactional
    public List<UserBook> getUserBorrowedBooks(User user) {
        return userBookRepository.findByUserAndIsBorrowed(user, true);
    }
    
    @Transactional
    public List<UserBook> getUserPurchasedBooks(User user) {
        return userBookRepository.findByUserAndIsBorrowed(user, false);
    }
    
    @Transactional
    public Map<String, Object> showUserBooks(User user) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User books retrieved successfully");
        
        List<UserBook> books = getUserBooks(user);
        
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("purchasedBooks", getUserPurchasedBooks(user).stream()
                .map(this::formatUserBook)
                .collect(Collectors.toList()));
        data.put("borrowedBooks", getUserBorrowedBooks(user).stream()
                .filter(UserBook::isActive)
                .map(this::formatUserBook)
                .collect(Collectors.toList()));
        
        response.put("data", data);
        return response;
    }
    
    @Transactional
    public Map<String, Object> showBorrowedBooks(User user) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "User borrowed books retrieved successfully");
        
        List<UserBook> borrowedBooks = getUserBorrowedBooks(user).stream()
                .filter(UserBook::isActive)
                .collect(Collectors.toList());
        
        if (borrowedBooks.isEmpty()) {
            response.put("success", false);
            response.put("message", "No borrowed books found!");
            return response;
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("books", borrowedBooks.stream()
                .map(this::formatUserBook)
                .collect(Collectors.toList()));
        
        response.put("data", data);
        return response;
    }
    
    /**
     * Increments the buys counter for a book and saves it to the database.
     * 
     * @param book The book to increment the buys counter for
     * @return The updated book
     */
    @Transactional
    public Book incrementBookBuys(Book book) {
        book.setBuys(book.getBuys() + 1);
        return bookRepository.save(book);
    }
    
    private Map<String, Object> formatUserBook(UserBook userBook) {
        Map<String, Object> result = new HashMap<>();
        result.put("id", userBook.getId());
        result.put("title", userBook.getBook().getTitle());
        result.put("author", userBook.getBook().getAuthor().getName());
        result.put("isBorrowed", userBook.isBorrowed());
        
        if (userBook.isBorrowed()) {
            result.put("borrowDays", userBook.getBorrowDays());
            result.put("startDate", userBook.getBorrowStartDate());
            result.put("endDate", userBook.getBorrowEndDate());
            result.put("isActive", userBook.isActive());
        }
        
        return result;
    }
} 