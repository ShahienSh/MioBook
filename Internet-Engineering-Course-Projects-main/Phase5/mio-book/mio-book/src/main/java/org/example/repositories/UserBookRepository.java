package org.example.repositories;

import org.example.models.Book;
import org.example.models.User;
import org.example.models.UserBook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserBookRepository extends JpaRepository<UserBook, Long> {
    List<UserBook> findByUser(User user);
    
    List<UserBook> findByBook(Book book);
    
    List<UserBook> findByUserAndIsBorrowed(User user, boolean isBorrowed);
    
    UserBook findByUserAndBook(User user, Book book);
    
    boolean existsByUserAndBook(User user, Book book);
} 