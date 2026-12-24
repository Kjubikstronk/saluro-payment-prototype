package com.saluro.controller;

import com.saluro.dto.CodeGenerateRequest;
import com.saluro.dto.CodeRedeemRequest;
import com.saluro.dto.CodeResponse;
import com.saluro.model.Code;
import com.saluro.security.UserPrincipal;
import com.saluro.service.CodeService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final CodeService codeService;

    public AdminController(CodeService codeService) {
        this.codeService = codeService;
    }

    @PostMapping("/codes/deposit/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public CodeResponse generateDepositCode(@AuthenticationPrincipal UserPrincipal principal,
                                             @Valid @RequestBody CodeGenerateRequest request) {
        Code code = codeService.generateDepositCode(request.amount(), principal.getUser().getId());
        return toCodeResponse(code);
    }

    @PostMapping("/codes/withdraw/redeem")
    public CodeResponse redeemWithdrawalCode(@AuthenticationPrincipal UserPrincipal principal,
                                             @Valid @RequestBody CodeRedeemRequest request) {
        Code code = codeService.redeemWithdrawalCode(request.code(), principal.getUser().getId());
        return toCodeResponse(code);
    }

    @GetMapping("/codes/deposit")
    public List<CodeResponse> getActiveDepositCodes() {
        Pageable pageable = PageRequest.of(0, 100);
        List<Code> codes = codeService.getActiveDepositCodes(pageable);
        return codes.stream()
                .map(this::toCodeResponse)
                .collect(Collectors.toList());
    }

    private CodeResponse toCodeResponse(Code code) {
        return new CodeResponse(
                code.getId(),
                code.getCode(),
                code.getType().name(),
                code.getOriginalAmount(),
                code.getRemainingAmount(),
                code.getCreatedAt(),
                code.getLastUsedAt()
        );
    }
}

