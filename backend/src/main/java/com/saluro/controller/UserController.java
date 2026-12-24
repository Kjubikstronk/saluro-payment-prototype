package com.saluro.controller;

import com.saluro.dto.BalanceResponse;
import com.saluro.dto.TransactionResponse;
import com.saluro.model.Transaction;
import com.saluro.model.User;
import com.saluro.repository.UserRepository;
import com.saluro.security.UserPrincipal;
import com.saluro.service.TransactionService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserRepository userRepository;
    private final TransactionService transactionService;

    public UserController(UserRepository userRepository, TransactionService transactionService) {
        this.userRepository = userRepository;
        this.transactionService = transactionService;
    }

    @GetMapping("/me")
    public BalanceResponse me(@AuthenticationPrincipal UserPrincipal principal) {
        User user = userRepository.findById(principal.getUser().getId())
                .orElse(principal.getUser());
        return new BalanceResponse(user.getId(), user.getUsername(), user.isAdmin(), user.getBalance());
    }

    @GetMapping("/transactions")
    public List<TransactionResponse> recentTransactions(@AuthenticationPrincipal UserPrincipal principal,
                                                        @RequestParam(name = "limit", defaultValue = "10") int limit) {
        List<Transaction> transactions = transactionService.recentTransactions(principal.getUser().getId(), limit);
        return transactions.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getSender().getUsername(),
                transaction.getRecipient().getUsername(),
                transaction.getAmount(),
                transaction.getTransactionType().name(),
                transaction.getMetadata(),
                transaction.getCreatedAt()
        );
    }
}
