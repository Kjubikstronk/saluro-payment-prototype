package com.saluro.service;

import com.saluro.model.Transaction;
import com.saluro.model.TransactionType;
import com.saluro.model.User;
import com.saluro.repository.TransactionRepository;
import com.saluro.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Transaction transfer(Long senderId, String recipientUsername, BigDecimal amount, String note) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new EmptyResultDataAccessException("Sender not found", 1));

        User recipient = userRepository.findByUsernameIgnoreCase(recipientUsername)
                .orElseThrow(() -> new IllegalArgumentException("Recipient not found"));

        if (!recipient.isActive()) {
            throw new IllegalStateException("Recipient account disabled");
        }

        if (sender.getId().equals(recipient.getId())) {
            throw new IllegalArgumentException("Cannot transfer to yourself");
        }

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        recipient.setBalance(recipient.getBalance().add(amount));
        userRepository.save(sender);
        userRepository.save(recipient);

        Transaction transaction = new Transaction(sender, recipient, amount, TransactionType.TRANSFER, note);
        return transactionRepository.save(transaction);
    }

    public List<Transaction> recentTransactions(Long userId, int limit) {
        int size = Math.min(Math.max(limit, 1), 50);
        Pageable pageable = PageRequest.of(0, size);
        return transactionRepository.findRecentTransactions(userId, pageable);
    }
}
