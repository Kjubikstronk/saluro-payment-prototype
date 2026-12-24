package com.saluro.service;

import com.saluro.dto.WithdrawalCodeDisplayResponse;
import com.saluro.model.Code;
import com.saluro.model.CodeType;
import com.saluro.model.Transaction;
import com.saluro.model.TransactionType;
import com.saluro.model.User;
import com.saluro.repository.CodeRepository;
import com.saluro.repository.TransactionRepository;
import com.saluro.repository.UserRepository;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CodeService {

    private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 16;
    private static final SecureRandom random = new SecureRandom();

    private final CodeRepository codeRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public CodeService(CodeRepository codeRepository, UserRepository userRepository,
            TransactionRepository transactionRepository) {
        this.codeRepository = codeRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    public String generateCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            if (i > 0 && i % 4 == 0) {
                code.append('-');
            }
            code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return code.toString();
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Code generateDepositCode(BigDecimal amount, Long adminId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new EmptyResultDataAccessException("Admin not found", 1));

        if (!admin.isAdmin()) {
            throw new IllegalStateException("Only admins can generate deposit codes");
        }

        String codeString;
        Code existingCode;
        do {
            codeString = generateCode();
            existingCode = codeRepository.findByCode(codeString).orElse(null);
        } while (existingCode != null);

        Code code = new Code(codeString, CodeType.DEPOSIT, amount, amount, admin, null);
        return codeRepository.save(code);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public WithdrawalCodeDisplayResponse generateWithdrawalCode(BigDecimal amount, Long userId) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EmptyResultDataAccessException("User not found", 1));

        if (user.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        String codeString;
        Code existingCode;
        do {
            codeString = generateCode();
            existingCode = codeRepository.findByCode(codeString).orElse(null);
        } while (existingCode != null);

        user.setBalance(user.getBalance().subtract(amount));
        userRepository.save(user);

        Code code = new Code(codeString, CodeType.WITHDRAWAL, amount, amount, user, user);
        code = codeRepository.save(code);

        Transaction transaction = new Transaction(user, user, amount, TransactionType.WITHDRAWAL,
                "Withdrawal code: " + CodeMask.mask(codeString));
        transactionRepository.save(transaction);

        return new WithdrawalCodeDisplayResponse(
                codeString,
                amount,
                code.getCreatedAt(),
                "Save this code! You will not be able to see it again.");
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Code redeemDepositCode(String codeString, Long userId) {
        Code code = codeRepository.findByCode(codeString)
                .orElseThrow(() -> new IllegalArgumentException("Code not found"));

        if (!code.isActive()) {
            throw new IllegalStateException("Code is no longer active");
        }

        // Allow both DEPOSIT and WITHDRAWAL codes to be redeemed (enables P2P
        // transfers)
        if (code.getType() != CodeType.DEPOSIT && code.getType() != CodeType.WITHDRAWAL) {
            throw new IllegalArgumentException("Invalid code type");
        }

        if (code.getRemainingAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Code has no remaining balance");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EmptyResultDataAccessException("User not found", 1));

        BigDecimal redeemAmount = code.getRemainingAmount();
        user.setBalance(user.getBalance().add(redeemAmount));
        userRepository.save(user);

        code.setRemainingAmount(BigDecimal.ZERO);
        code.setActive(false);
        code.setLastUsedAt(java.time.Instant.now());
        code.setCreatedFor(user);
        code = codeRepository.save(code);

        Transaction transaction = new Transaction(user, user, redeemAmount, TransactionType.DEPOSIT,
                "Deposit code: " + CodeMask.mask(codeString));
        transactionRepository.save(transaction);

        return code;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Code redeemWithdrawalCode(String codeString, Long adminId) {
        Code code = codeRepository.findByCode(codeString)
                .orElseThrow(() -> new IllegalArgumentException("Code not found"));

        if (!code.isActive()) {
            throw new IllegalStateException("Code has already been redeemed");
        }

        if (code.getType() != CodeType.WITHDRAWAL) {
            throw new IllegalArgumentException("Invalid code type");
        }

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new EmptyResultDataAccessException("Admin not found", 1));

        if (!admin.isAdmin()) {
            throw new IllegalStateException("Only admins can redeem withdrawal codes");
        }

        code.setActive(false);
        code.setLastUsedAt(java.time.Instant.now());
        return codeRepository.save(code);
    }

    public List<Code> getUserWithdrawalCodes(Long userId) {
        Pageable pageable = PageRequest.of(0, 50);
        return codeRepository.findActiveWithdrawalCodesByUser(userId, pageable);
    }

    public List<Code> getActiveDepositCodes(Pageable pageable) {
        return codeRepository.findActiveCodesByType(CodeType.DEPOSIT, pageable);
    }
}
