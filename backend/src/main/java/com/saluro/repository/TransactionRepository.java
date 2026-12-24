package com.saluro.repository;

import com.saluro.model.Transaction;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t JOIN FETCH t.sender JOIN FETCH t.recipient WHERE t.sender.id = :userId OR t.recipient.id = :userId ORDER BY t.createdAt DESC")
    List<Transaction> findRecentTransactions(@Param("userId") Long userId, Pageable pageable);
}
