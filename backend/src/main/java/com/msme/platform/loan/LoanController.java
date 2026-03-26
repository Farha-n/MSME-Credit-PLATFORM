package com.msme.platform.loan;

import com.msme.platform.common.api.ApiResponse;
import com.msme.platform.common.api.PagedResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    @SuppressWarnings("null")
    public ApiResponse<LoanApplicationResponse> create(
            @Valid @RequestBody LoanApplicationCreateRequest request,
            Authentication authentication) {
        return ApiResponse.ok("Loan application created", loanService.create(request, authentication));
    }

    @GetMapping
    public ApiResponse<PagedResponse<LoanApplicationResponse>> list(
            @RequestParam @NonNull Long msmeProfileId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        return ApiResponse.ok("Loan applications fetched", loanService.listByProfile(msmeProfileId, page, size, authentication));
    }

    @PostMapping("/{loanApplicationId}/evaluate")
    public ApiResponse<LoanDecisionResponse> evaluate(
            @PathVariable @NonNull Long loanApplicationId,
            Authentication authentication) {
        return ApiResponse.ok("Loan evaluated", loanService.evaluate(loanApplicationId, authentication));
    }

    @GetMapping("/{loanApplicationId}/decision")
    public ApiResponse<LoanDecisionResponse> getDecision(
            @PathVariable @NonNull Long loanApplicationId,
            Authentication authentication) {
        return ApiResponse.ok("Loan decision fetched", loanService.getDecision(loanApplicationId, authentication));
    }
}
