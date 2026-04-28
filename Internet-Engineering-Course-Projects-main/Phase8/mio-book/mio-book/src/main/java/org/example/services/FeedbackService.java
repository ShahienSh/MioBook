package org.example.services;

import jakarta.transaction.Transactional;
import org.example.exceptions.ConflictException;
import org.example.exceptions.ResourceNotFoundException;
import org.example.models.Book;
import org.example.models.Feedback;
import org.example.models.User;
import org.example.repositories.BookRepository;
import org.example.repositories.FeedbackRepository;
import org.example.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class FeedbackService {
    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    @Autowired
    public FeedbackService(FeedbackRepository feedbackRepository,
                           UserRepository userRepository,
                           BookRepository bookRepository) {
        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    // 1. Create Feedback
    public Feedback createFeedback(Long userId, String bookTitle,
                                   Integer rating, String comment) {
        // Validate rating
        if(rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1-5");
        }

        // Find entities
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Book book = bookRepository.findByTitle(bookTitle);
        if (book == null) {
            throw new ResourceNotFoundException("Book not found");
        }

        // Check for existing feedback
        if(feedbackRepository.existsByUserAndBook(user, book)) {
            throw new ConflictException("User already reviewed this book");
        }

        // Create and save feedback
        Feedback feedback = new Feedback(user, book, rating, comment);
        Feedback savedFeedback = feedbackRepository.save(feedback);

        // Update book's review count
        book.setReviews(book.getReviews() + 1);
        bookRepository.save(book);

        return savedFeedback;
    }

    // 2. Get Feedback by Book
    public List<Feedback> getFeedbacksForBook(String bookTitle) {
        return feedbackRepository.findByBook_Title(bookTitle);
    }

    // 3. Get Feedback by User
    public List<Feedback> getFeedbacksByUser(Long userId) {
        return feedbackRepository.findByUser_Id(userId);
    }

    // 4. Calculate Average Rating
    public Double calculateAverageRating(String bookTitle) {
        List<Feedback> feedbacks = getFeedbacksForBook(bookTitle);
        if(feedbacks.isEmpty()) return 0.0;

        return feedbacks.stream()
                .mapToInt(Feedback::getRate)
                .average()
                .orElse(0.0);
    }

    // 5. Delete Feedback
    public void deleteFeedback(Long feedbackId) {
        Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found"));

        // Update book's review count
        Book book = feedback.getBook();
        book.setReviews(book.getReviews() - 1);
        bookRepository.save(book);

        feedbackRepository.delete(feedback);
    }

    // 6. Convert to DTO
    public Map<String, Object> convertToDto(Feedback feedback) {
        return Map.of(
                "username", feedback.getUser().getUsername(),
                "title", feedback.getBook().getTitle(),
                "rating", feedback.getRate(),
                "comment", feedback.getComment(),
                "date", feedback.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }

    // 7. Delete existing feedback for a user and book
    public void deleteExistingFeedback(Long userId, String bookTitle) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Book book = bookRepository.findByTitle(bookTitle);
        if (book == null) {
            throw new ResourceNotFoundException("Book not found");
        }
        
        // Find any existing feedback
        List<Feedback> existingFeedbacks = feedbackRepository.findByUser_IdAndBook_Title(userId, bookTitle);
        
        for (Feedback feedback : existingFeedbacks) {
            // Update book's review count before deleting
            Book feedbackBook = feedback.getBook();
            feedbackBook.setReviews(feedbackBook.getReviews() - 1);
            bookRepository.save(feedbackBook);
            
            // Delete the feedback
            feedbackRepository.delete(feedback);
        }
    }
}