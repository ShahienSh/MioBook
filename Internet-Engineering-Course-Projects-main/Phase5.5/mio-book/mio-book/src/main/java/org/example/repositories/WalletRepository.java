package repositories;

import models.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface WalletRepository extends JpaRepository<Wallet, String> {
    // Replace findByUsername with a query that uses the Customer relationship
    @Query("SELECT w FROM Wallet w WHERE w.customer.username = :username")
    Wallet findByCustomerUsername(String username);
}