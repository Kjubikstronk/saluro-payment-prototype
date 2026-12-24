package com.saluro.controller;

import com.saluro.dto.CodeRedeemRequest;
import com.saluro.dto.CodeResponse;
import com.saluro.dto.CodeWithdrawRequest;
import com.saluro.dto.WithdrawalCodeDisplayResponse;
import com.saluro.model.Code;
import com.saluro.security.UserPrincipal;
import com.saluro.service.CodeMask;
import com.saluro.service.CodeService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/codes")
public class CodeController {

    private final CodeService codeService;

    public CodeController(CodeService codeService) {
        this.codeService = codeService;
    }

    @PostMapping("/deposit/redeem")
    public CodeResponse redeemDepositCode(@AuthenticationPrincipal UserPrincipal principal,
                                          @Valid @RequestBody CodeRedeemRequest request) {
        Code code = codeService.redeemDepositCode(request.code(), principal.getUser().getId());
        return toCodeResponse(code, code.getCode());
    }

    @PostMapping("/withdraw/generate")
    public WithdrawalCodeDisplayResponse generateWithdrawalCode(@AuthenticationPrincipal UserPrincipal principal,
                                                                 @Valid @RequestBody CodeWithdrawRequest request) {
        return codeService.generateWithdrawalCode(request.amount(), principal.getUser().getId());
    }

    @GetMapping("/withdraw")
    public List<CodeResponse> getUserWithdrawalCodes(@AuthenticationPrincipal UserPrincipal principal) {
        List<Code> codes = codeService.getUserWithdrawalCodes(principal.getUser().getId());
        return codes.stream()
                .map(code -> toCodeResponse(code, CodeMask.mask(code.getCode())))
                .collect(Collectors.toList());
    }

    private CodeResponse toCodeResponse(Code code, String displayedCode) {
        return new CodeResponse(
                code.getId(),
                displayedCode,
                code.getType().name(),
                code.getOriginalAmount(),
                code.getRemainingAmount(),
                code.getCreatedAt(),
                code.getLastUsedAt()
        );
    }
}

