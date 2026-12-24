package com.saluro.controller;

import com.saluro.dto.TransactionResponse;
import com.saluro.dto.TransferRequest;
import com.saluro.model.Transaction;
import com.saluro.security.UserPrincipal;
import com.saluro.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transfer")
    public TransactionResponse transfer(@AuthenticationPrincipal UserPrincipal principal,
                                        @Valid @RequestBody TransferRequest request) {
        Transaction transaction = transactionService.transfer(
                principal.getUser().getId(),
                request.recipientUsername(),
                request.amount(),
                request.note()
        );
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
