package org.example.repositories;

import org.example.models.Feedback;
import org.example.models.User;
import org.example.models.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    // Check if feedback exists for user and book
    boolean existsByUserAndBook(User user, Book book);

    // Find feedbacks for a book
    List<Feedback> findByBook_Title(String bookTitle);

    // Find feedbacks by user ID
    List<Feedback> findByUser_Id(Long userId);
    
    // Find feedbacks by user ID and book title
    List<Feedback> findByUser_IdAndBook_Title(Long userId, String bookTitle);
}