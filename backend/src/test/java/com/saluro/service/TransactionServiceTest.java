package com.saluro.service;

import com.saluro.model.Transaction;
import com.saluro.model.TransactionType;
import com.saluro.model.User;
import com.saluro.repository.TransactionRepository;
import com.saluro.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    private User sender;
    private User recipient;

    @BeforeEach
    void setUp() {
        sender = new User();
        sender.setId(1L);
        sender.setUsername("sender");
        sender.setBalance(BigDecimal.valueOf(100.0));

        recipient = new User();
        recipient.setId(2L);
        recipient.setUsername("recipient");
        recipient.setBalance(BigDecimal.valueOf(50.0));
    }

    @Test
    void testTransfer_Success() {
        // Arrange
        BigDecimal amount = BigDecimal.valueOf(25.0);
        when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(userRepository.findByUsernameIgnoreCase("recipient")).thenReturn(Optional.of(recipient));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction t = invocation.getArgument(0);
            t.setId(1L);
            return t;
        });
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Transaction result = transactionService.transfer(1L, "recipient", amount, "Test transfer");

        // Assert
        assertNotNull(result);
        assertEquals(TransactionType.TRANSFER, result.getTransactionType());
        assertEquals(amount.doubleValue(), result.getAmount().doubleValue(), 0.01);
        assertEquals(75.0, sender.getBalance().doubleValue(), 0.01);
        assertEquals(75.0, recipient.getBalance().doubleValue(), 0.01);
        verify(transactionRepository, times(1)).save(any(Transaction.class));
        verify(userRepository, times(2)).save(any(User.class));
    }

    @Test
    void testTransfer_InsufficientBalance() {
        // Arrange
        sender.setBalance(BigDecimal.valueOf(10.0));
        BigDecimal amount = BigDecimal.valueOf(25.0);
        when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(userRepository.findByUsernameIgnoreCase("recipient")).thenReturn(Optional.of(recipient));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.transfer(1L, "recipient", amount, "Test transfer");
        });
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void testTransfer_RecipientNotFound() {
        // Arrange
        BigDecimal amount = BigDecimal.valueOf(25.0);
        when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(userRepository.findByUsernameIgnoreCase("nonexistent")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.transfer(1L, "nonexistent", amount, "Test transfer");
        });
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void testTransfer_SelfTransfer() {
        // Arrange
        BigDecimal amount = BigDecimal.valueOf(25.0);
        when(userRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(userRepository.findByUsernameIgnoreCase("sender")).thenReturn(Optional.of(sender));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            transactionService.transfer(1L, "sender", amount, "Test transfer");
        });
        verify(transactionRepository, never()).save(any());
    }
}
