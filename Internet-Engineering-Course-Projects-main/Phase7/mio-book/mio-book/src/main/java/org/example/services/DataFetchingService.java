package org.example.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.example.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.example.repositories.UserRepository;
import org.example.repositories.AuthorRepository;
import org.example.repositories.BookRepository;
import org.example.repositories.GenreRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.example.repositories.WalletRepository;
import org.example.repositories.FeedbackRepository;
import org.example.repositories.UserBookRepository;

@Service
public class DataFetchingService {
    private static final Logger logger = LoggerFactory.getLogger(DataFetchingService.class); // Add logger field

    private final UserRepository userRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final AuthorRepository authorRepository;
    private BookRepository bookRepository;
    private GenreRepository genreRepository;
    private WalletRepository walletRepository;
    private final FeedbackRepository feedbackRepository;
    private final UserBookRepository userBookRepository;
    private final String baseUrl = "http://194.60.231.242:8000/";
    private final String usersEndpoint = "users";
    private final String authorsEndpoint = "authors";
    private final String booksEndpoint = "books";
    private final String reviewsEndpoint = "reviews";

    @Autowired
    public DataFetchingService(UserRepository userRepository, AuthorRepository authorRepository,
                               BookRepository bookRepository, GenreRepository genreRepository,
                               WalletRepository walletRepository, FeedbackRepository feedbackRepository,
                               UserBookRepository userBookRepository) {
        this.userRepository = userRepository;
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.genreRepository = genreRepository;
        this.walletRepository = walletRepository;
        this.feedbackRepository = feedbackRepository;
        this.userBookRepository = userBookRepository;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Transactional
    public void fetchAndAddUsers() {
        String url = baseUrl + usersEndpoint;
        try {
            logger.info("Fetching users from {}", url);
            String jsonResponse = restTemplate.getForObject(url, String.class);
            if (jsonResponse == null || jsonResponse.isEmpty()) {
                logger.error("Empty response from API: {}", url);
                throw new RuntimeException("Empty response from API");
            }
            logger.debug("Users JSON: {}", jsonResponse);
            List<Map<String, Object>> users = objectMapper.readValue(jsonResponse, List.class);
            logger.info("Found {} users in response", users.size());

            for (Map<String, Object> userData : users) {
                String username = (String) userData.get("username");
                String email = (String) userData.get("email");
                logger.debug("Processing user: {}", username);

                // Check if user already exists
                if (userRepository.findByUsername(username) != null) {
                    logger.info("Skipping user with existing username: {}", username);
                    continue;
                }
                if (userRepository.findByEmail(email) != null) {
                    logger.info("Skipping user with existing email: {}", email);
                    continue;
                }

                String password = (String) userData.get("password");
                String role = (String) userData.get("role");
                Map<String, String> addressData = (Map<String, String>) userData.get("address");
                if (addressData == null || addressData.get("country") == null || addressData.get("city") == null) {
                    logger.warn("Invalid address for user {}, skipping", username);
                    continue;
                }
                Address address = new Address(addressData.get("country"), addressData.get("city"));

                User user;
                if ("admin".equals(role)) {
                    user = new Admin(username, password, email, address);
                    userRepository.save(user);
                    logger.info("Added admin user: {}", username);
                } else {
                    // Create customer first
                    Customer customer = new Customer(username, password, email, address);
                    // Save customer first to get an ID
                    userRepository.save(customer);
                    logger.debug("Saved customer: {}", username);
                    
                    // Create wallet with the saved customer
                    Wallet wallet = new Wallet(customer, 0);
                    // Set bidirectional relationship
                    customer.setWallet(wallet);
                    wallet.setCustomer(customer);
                    
                    // Save wallet
                    walletRepository.save(wallet);
                    logger.debug("Saved wallet for customer: {}", username);
                    
                    // Update customer with wallet
                    userRepository.save(customer);
                    logger.info("Added customer user: {}", username);
                    
                    user = customer;
                }
            }
        } catch (Exception e) {
            logger.error("Failed to fetch and add users: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch and add users: " + e.getMessage());
        }
    }
    public void fetchAndAddAuthors() {
        String url = "http://194.60.231.242:8000/authors";
        try {
            String jsonResponse = restTemplate.getForObject(url, String.class);
            List<Map<String, Object>> authors = objectMapper.readValue(jsonResponse, List.class);

            // فرض می‌کنیم یه ادمین پیش‌فرض برای نویسنده‌ها وجود داره
            User defaultAdmin = userRepository.findByUsername("admin");
            if (defaultAdmin == null || !(defaultAdmin instanceof Admin)) {
                throw new RuntimeException("No admin user found to assign authors");
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            for (Map<String, Object> authorData : authors) {
                String name = (String) authorData.get("name");

                // چک کن نویسنده قبلاً وجود نداشته باشه
                if (authorRepository.findByName(name) != null) {
                    continue;
                }

                String penName = (String) authorData.get("penName");
                String nationality = (String) authorData.get("nationality");
                LocalDate born = LocalDate.parse((String) authorData.get("born"), formatter);
                LocalDate died = null;
                if (authorData.get("died") != null) {
                    died = LocalDate.parse((String) authorData.get("died"), formatter);
                }
                String image = (String) authorData.get("image");

                Author author = new Author(name, penName, nationality, born, died, image, defaultAdmin);
                authorRepository.save(author);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to fetch and add authors: " + e.getMessage());
        }
    }

    public void fetchAndAddBooks() {
        String url = "http://194.60.231.242:8000/books";
        try {
            String jsonResponse = restTemplate.getForObject(url, String.class);
            List<Map<String, Object>> books = objectMapper.readValue(jsonResponse, List.class);

            User defaultAdmin = userRepository.findByUsername("admin");
            if (defaultAdmin == null || !(defaultAdmin instanceof Admin)) {
                throw new RuntimeException("No admin user found to assign books");
            }

            for (Map<String, Object> bookData : books) {
                String title = (String) bookData.get("title");
                if (bookRepository.findByTitle(title) != null) {
                    continue;
                }

                String authorName = (String) bookData.get("author");
                Author author = authorRepository.findByName(authorName);
                if (author == null) {
                    // Optionally, create a new author or skip
                    continue;
                }

                List<String> genreNames = (List<String>) bookData.get("genres");
                List<Genre> genres = new ArrayList<>();
                for (String genreName : genreNames) {
                    Genre genre = genreRepository.findByName(genreName);
                    if (genre == null) {
                        genre = new Genre(genreName);
                        genreRepository.save(genre);
                    }
                    genres.add(genre);
                }

                String publisher = (String) bookData.get("publisher");
                int year = (int) bookData.get("year");
                int price = bookData.get("price") != null ? (int) bookData.get("price") : 0;
                String synopsis = (String) bookData.get("synopsis");
                String content = bookData.get("content") != null ? (String) bookData.get("content") : "";
                String image = bookData.get("image") != null ? (String) bookData.get("image") :
                        "http://localhost:5173/src/assets/images/book-image.png";

                Book book = new Book(title, author, defaultAdmin, publisher, year, genres, price, synopsis, content, image);
                bookRepository.save(book);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to fetch and add books: " + e.getMessage());
        }
    }

    @Transactional
    public void fetchAndAddFeedbacks() {
        String url = baseUrl + reviewsEndpoint;
        try {
            logger.info("Fetching reviews from {}", url);
            String jsonResponse = restTemplate.getForObject(url, String.class);
            if (jsonResponse == null || jsonResponse.isEmpty()) {
                logger.error("Empty response from API: {}", url);
                throw new RuntimeException("Empty response from API");
            }
            
            List<Map<String, Object>> reviews = objectMapper.readValue(jsonResponse, List.class);
            logger.info("Found {} reviews in response", reviews.size());

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            
            for (Map<String, Object> reviewData : reviews) {
                String username = (String) reviewData.get("username");
                String bookTitle = (String) reviewData.get("title");
                Integer rating = (Integer) reviewData.get("rate");
                String comment = (String) reviewData.get("comment");
                String dateStr = (String) reviewData.get("date");
                
                logger.debug("Processing review: {} for book {}", username, bookTitle);
                
                // Find user and book
                User user = userRepository.findByUsername(username);
                if (user == null) {
                    logger.warn("User {} not found for review, skipping", username);
                    continue;
                }
                
                Book book = bookRepository.findByTitle(bookTitle);
                if (book == null) {
                    logger.warn("Book {} not found for review, skipping", bookTitle);
                    continue;
                }
                
                // Check if feedback already exists
                if (feedbackRepository.existsByUserAndBook(user, book)) {
                    logger.info("Feedback already exists for user {} and book {}, skipping", username, bookTitle);
                    continue;
                }
                
                // Note: Bypassing ownership check when importing initial data
                // Normally, we would check if user owns the book before allowing feedback
                
                Feedback feedback = new Feedback(user, book, rating, comment);
                feedbackRepository.save(feedback);
                
                // Update book's review count
                book.setReviews(book.getReviews() + 1);
                bookRepository.save(book);
                
                // This is a special case for initial data load - create a UserBook relationship
                // so users can access the book content (if they don't already have it)
                if (!userBookRepository.existsByUserAndBook(user, book)) {
                    UserBook userBook = new UserBook(user, book);
                    userBookRepository.save(userBook);
                    logger.info("Created UserBook relationship for {} and book {} to support review", username, bookTitle);
                }
                
                logger.info("Added review from {} for book {}", username, bookTitle);
            }
        } catch (Exception e) {
            logger.error("Failed to fetch and add reviews: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch and add reviews: " + e.getMessage());
        }
    }
}