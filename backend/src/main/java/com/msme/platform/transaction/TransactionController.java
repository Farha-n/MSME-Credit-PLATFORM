package com.msme.platform.transaction;

import com.msme.platform.common.api.ApiResponse;
import com.msme.platform.common.api.PagedResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    @SuppressWarnings("null")
    public ApiResponse<TransactionResponse> create(
            @Valid @RequestBody TransactionCreateRequest request,
            Authentication authentication) {
        return ApiResponse.ok("Transaction created", transactionService.create(request, authentication));
    }

    @GetMapping
    @SuppressWarnings("null")
    public ApiResponse<PagedResponse<TransactionResponse>> list(
            @RequestParam Long msmeProfileId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        return ApiResponse.ok("Transactions fetched", transactionService.listByProfile(msmeProfileId, page, size, authentication));
    }
}
