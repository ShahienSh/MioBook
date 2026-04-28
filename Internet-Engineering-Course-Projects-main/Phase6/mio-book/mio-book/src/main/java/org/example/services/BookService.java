package org.example.services;

import jakarta.transaction.Transactional;
import org.example.models.*;
import org.example.repositories.BookRepository;
import org.example.repositories.GenreRepository;
import org.example.repositories.UserBookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class BookService {
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);
    
    private final BookRepository bookRepository;
    private final GenreRepository genreRepository;
    private final UserService userService;
    private final UserBookRepository userBookRepository;
    private final FeedbackService feedbackService;
    
    private final Map<String, List<Review>> comments = new HashMap<>();
    
    @Autowired
    public BookService(BookRepository bookRepository, GenreRepository genreRepository, 
                      UserService userService, UserBookRepository userBookRepository,
                      FeedbackService feedbackService) {
        this.bookRepository = bookRepository;
        this.genreRepository = genreRepository;
        this.userService = userService;
        this.userBookRepository = userBookRepository;
        this.feedbackService = feedbackService;
    }
    
    public void setCommentsMap(Map<String, List<Review>> comments) {
        this.comments.clear();
        this.comments.putAll(comments);
    }
    
    public Map<String, Object> show_book_averageRate(Book book) {
        Map<String, Object> average = new HashMap<>();
        
        // Get the average from the database
        Double averageRating = feedbackService.calculateAverageRating(book.getTitle());
        
        // Count the number of reviews
        List<Feedback> feedbacks = feedbackService.getFeedbacksForBook(book.getTitle());
        int numberOfReviews = feedbacks.size();
        
        // Also check the legacy in-memory map for compatibility
        double sum = 0, additionalReviews = 0;
        for (Map.Entry<String, List<Review>> entry : comments.entrySet()) {
            List<Review> reviews = entry.getValue();
            for (Review review : reviews) {
                if (review.getBook().equals(book)) {
                    // Check if this review is already in the database to avoid double counting
                    boolean alreadyInDatabase = false;
                    for (Feedback feedback : feedbacks) {
                        if (feedback.getUser().getUsername().equals(review.getUser().getUsername()) &&
                            feedback.getBook().equals(book)) {
                            alreadyInDatabase = true;
                            break;
                        }
                    }
                    
                    if (!alreadyInDatabase) {
                        sum = sum + (double) review.getRate();
                        additionalReviews = additionalReviews + 1;
                    }
                }
            }
        }
        
        // Combine database and in-memory ratings if there are any additional reviews
        if (additionalReviews > 0) {
            double totalReviews = numberOfReviews + additionalReviews;
            if (numberOfReviews > 0) {
                averageRating = ((averageRating * numberOfReviews) + sum) / totalReviews;
            } else {
                averageRating = sum / additionalReviews;
            }
            numberOfReviews += additionalReviews;
        }
        
        average.put("getAverageRating", averageRating);
        average.put("getNumberOfReviews", numberOfReviews);
        return average;
    }
    
    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> add_book(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Book added successfully.");

        if (userService.getLoggedInUserObject() == null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        if (!(userService.getLoggedInUserObject() instanceof Admin)) {
            response.put("success", false);
            response.put("message", "Only admins can add books!");
            return response;
        }

        String title = (String) com.get("title");
        if (bookRepository.findByTitle(title) != null) {
            response.put("success", false);
            response.put("message", "Book title is already taken!");
            return response;
        }
        
        String authorName = (String) com.get("author");
        Author author = userService.getAuthorRepository().findByName(authorName);
        if (author == null) {
            response.put("success", false);
            response.put("message", "There is no author with the name given!");
            return response;
        }
        
        List<String> genreNames = (List<String>) com.get("genres");
        if (genreNames == null || genreNames.isEmpty()) {
            response.put("success", false);
            response.put("message", "At least one genre should be written!");
            return response;
        }
        
        List<Genre> genres = new ArrayList<>();
        for (String genreName : genreNames) {
            Genre genre = genreRepository.findByName(genreName);
            if (genre == null) {
                genre = new Genre(genreName);
                genreRepository.save(genre);
            }
            genres.add(genre);
        }

        String publisher = (String) com.get("publisher");
        int year = (int) com.get("year");
        
        // Handle price which can be Double or Integer
        double price;
        Object priceObj = com.get("price");
        if (priceObj instanceof Integer) {
            price = ((Integer) priceObj).doubleValue();
        } else if (priceObj instanceof Double) {
            price = (Double) priceObj;
        } else {
            try {
                price = Double.parseDouble(priceObj.toString());
            } catch (Exception e) {
                response.put("success", false);
                response.put("message", "Price must be a valid number");
                return response;
            }
        }
        
        String synopsis = (String) com.get("synopsis");
        String content = (String) com.get("content");
        String image = "http://localhost:5173/src/assets/images/book-image.png";
        if (com.containsKey("image")) {
            image = (String) com.get("image");
        }

        Book book = new Book(title, author, userService.getLoggedInUserObject(), publisher, year, genres, price, synopsis, content, image);
        bookRepository.save(book);
        return response;
    }
    
    @Transactional
    public Map<String, Object> show_book_details(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Book details retrieved successfully.");

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

        double averageRating = (double) show_book_averageRate(book).get("getAverageRating");

        Map<String, Object> data = book.show_book_details(averageRating);
        response.put("data", data);
        return response;
    }
    
    @Transactional
    public Map<String, Object> show_book_content(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Book content retrieved successfully.");

        if (userService.getLoggedInUserObject() == null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        User user = userService.getLoggedInUserObject();
        String username = user.getUsername();

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

        if (!userBookRepository.existsByUserAndBook(user, book)) {
            response.put("success", false);
            response.put("message", "You don't have access to this specific book!");
            return response;
        }

        Map<String, Object> data = book.show_book_content();
        response.put("data", data);
        return response;
    }
    
    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> show_book_reviews(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Book reviews retrieved successfully.");

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("title", title);

        // Get reviews from the database through FeedbackService
        List<Feedback> feedbacks = feedbackService.getFeedbacksForBook(title);
        ArrayList<Map<String, Object>> data_review = new ArrayList<>();
        
        for (Feedback feedback : feedbacks) {
            data_review.add(feedbackService.convertToDto(feedback));
        }

        // Also include in-memory reviews for backward compatibility
        for (Map.Entry<String, List<Review>> entry : comments.entrySet()) {
            List<Review> reviews = entry.getValue();
            for (Review review : reviews) {
                if (review.getBook().equals(book)) {
                    // Check if we already have this review from the database
                    boolean alreadyIncluded = false;
                    for (Map<String, Object> existingReview : data_review) {
                        if (existingReview.get("username").equals(review.getUser().getUsername()) &&
                            existingReview.get("title").equals(review.getBook().getTitle())) {
                            alreadyIncluded = true;
                            break;
                        }
                    }
                    
                    if (!alreadyIncluded) {
                        data_review.add(review.show_book_review());
                    }
                }
            }
        }

        // Calculate average rating from database
        Double averageRating = feedbackService.calculateAverageRating(title);
        data.put("averageRating", averageRating);

        int page = com.containsKey("page") ? Integer.parseInt((String) com.get("page")) : 1;
        int limit = com.containsKey("limit") ? Integer.parseInt((String) com.get("limit")) : 10;

        int totalItems = data_review.size();
        int totalPages = (int) Math.ceil((double) totalItems / limit);
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, totalItems);

        List<Map<String, Object>> paginatedReviews = data_review.subList(start, end);

        data.put("reviews", paginatedReviews);
        data.put("totalItems", totalItems);
        data.put("totalPages", totalPages);
        data.put("currentPage", page);
        data.put("itemsPerPage", limit);

        response.put("data", data);
        return response;
    }
    
    @SuppressWarnings("unchecked")
    public Map<String, Object> add_review(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.clear();
        response.put("success", true);
        response.put("message", "Review added successfully.");

        if (userService.getLoggedInUserObject() == null) {
            response.put("success", false);
            response.put("message", "You have to login first!");
            return response;
        }

        User user = userService.getLoggedInUserObject();
        String username = user.getUsername();
        if (!(userService.getLoggedInUserObject() instanceof Customer)) {
            response.put("success", false);
            response.put("message", "User should be customer!");
            return response;
        }

        String title = (String) com.get("title");
        Book book = bookRepository.findByTitle(title);
        if (book == null) {
            response.put("success", false);
            response.put("message", "Book doesn't exist!");
            return response;
        }

        int rate = (int) com.get("rate");
        if (rate > 5 || rate < 1) {
            response.put("success", false);
            response.put("message", "Rating should be some natural number between 1, 5!");
            return response;
        }

        String comment = (String) com.get("comment");

        if (!userBookRepository.existsByUserAndBook(user, book)) {
            response.put("success", false);
            response.put("message", "You can't comment on a book, you don't have!");
            return response;
        }

        try {
            // First check and delete any existing feedback from this user for this book
            feedbackService.deleteExistingFeedback(user.getId(), book.getTitle());
            
            // Create a new feedback record in the database
            feedbackService.createFeedback(user.getId(), book.getTitle(), rate, comment);
            
            // Legacy in-memory code - keep for compatibility with other parts of the app
            Review review = new Review(user, book, rate, comment);
            if (!comments.containsKey(username)) {
                comments.put(username, new ArrayList<>());
            }

            int address = -1;
            for (int i = 0; i < comments.get(username).size(); i++) {
                if (comments.get(username).get(i).getBook() == book) {
                    address = i;
                }
            }

            if (address != -1) {
                comments.get(username).remove(address);
            }
            comments.get(username).add(review);
            
            // Note: We don't need to call book.upReview() as this is handled by FeedbackService
        } catch (Exception e) {
            logger.error("Failed to add review: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Failed to add review: " + e.getMessage());
        }
        
        return response;
    }
    
    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> search_books(Map<String, Object> com) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Books retrieved successfully.");

        List<Book> matchedBooks = bookRepository.findAll();
        if (com.containsKey("title")) {
            String title = (String) com.get("title");
            matchedBooks = matchedBooks.stream()
                    .filter(book -> book.getTitle().toLowerCase().contains(title.toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (com.containsKey("name")) {
            String authorName = (String) com.get("name");
            matchedBooks = matchedBooks.stream()
                    .filter(book -> book.getAuthor().getName().toLowerCase().contains(authorName.toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (com.containsKey("genre")) {
            String genre = (String) com.get("genre");
            if (!genre.isEmpty()) {
                matchedBooks = matchedBooks.stream()
                        .filter(book -> book.getGenres().stream().anyMatch(g -> g.getName().equalsIgnoreCase(genre)))
                        .collect(Collectors.toList());
            }
        }

        if (com.containsKey("from") || com.containsKey("to")) {
            String fromStr = (String) com.get("from");
            String toStr = (String) com.get("to");
            int from = fromStr.isEmpty() ? 0 : Integer.parseInt(fromStr);
            int to = toStr.isEmpty() ? Integer.MAX_VALUE : Integer.parseInt(toStr);
            matchedBooks = matchedBooks.stream()
                    .filter(book -> book.getYear() >= from && book.getYear() <= to)
                    .collect(Collectors.toList());
        }

        List<Map<String, Object>> formattedBooks = matchedBooks.stream()
                .map(this::formatBook)
                .collect(Collectors.toList());

        if (com.containsKey("sort_by")) {
            String sortBy = (String) com.get("sort_by");
            String sortOrder = com.containsKey("sort_order") ? (String) com.get("sort_order") : "asc";

            if (sortBy.equals("rating")) {
                formattedBooks.sort((b1, b2) -> {
                    double rating1 = (double) show_book_averageRate(bookRepository.findByTitle((String) b1.get("title"))).get("getAverageRating");
                    double rating2 = (double) show_book_averageRate(bookRepository.findByTitle((String) b2.get("title"))).get("getAverageRating");
                    return sortOrder.equals("asc") ? Double.compare(rating1, rating2) : Double.compare(rating2, rating1);
                });
            } else if (sortBy.equals("reviews")) {
                formattedBooks.sort((b1, b2) -> {
                    int reviews1 = bookRepository.findByTitle((String) b1.get("title")).getReviews();
                    int reviews2 = bookRepository.findByTitle((String) b2.get("title")).getReviews();
                    return sortOrder.equals("asc") ? Integer.compare(reviews1, reviews2) : Integer.compare(reviews2, reviews1);
                });
            } else if (sortBy.equals("time")) {
                formattedBooks.sort((b1, b2) -> {
                    Book book1 = bookRepository.findByTitle((String) b1.get("title"));
                    Book book2 = bookRepository.findByTitle((String) b2.get("title"));
                    return sortOrder.equals("asc") ? book1.getTimestamp().compareTo(book2.getTimestamp()) : book2.getTimestamp().compareTo(book1.getTimestamp());
                });
            } else if (sortBy.equals("price")) {
                formattedBooks.sort((b1, b2) -> {
                    double price1 = bookRepository.findByTitle((String) b1.get("title")).getPrice();
                    double price2 = bookRepository.findByTitle((String) b2.get("title")).getPrice();
                    return sortOrder.equals("asc") ? Double.compare(price1, price2) : Double.compare(price2, price1);
                });
            }
        }
        
        int page = 1;
        int limit = 10;

        if (com.containsKey("page")) {
            String pageStr = (String) com.get("page");
            page = Integer.parseInt(pageStr);
        }

        if (com.containsKey("limit")) {
            String limitStr = (String) com.get("limit");
            limit = Integer.parseInt(limitStr);
        }

        int totalItems = formattedBooks.size();
        int totalPages = (int) Math.ceil((double) totalItems / limit);
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, totalItems);

        List<Map<String, Object>> paginatedBooks = formattedBooks.subList(start, end);

        Map<String, Object> data = new HashMap<>();
        data.put("books", paginatedBooks);
        data.put("totalItems", totalItems);
        data.put("totalPages", totalPages);
        data.put("currentPage", page);
        data.put("itemsPerPage", limit);

        response.put("data", data);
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