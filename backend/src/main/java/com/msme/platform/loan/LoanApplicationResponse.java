package com.msme.platform.loan;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record LoanApplicationResponse(
        Long id,
        Long msmeProfileId,
        BigDecimal requestedAmount,
        Integer tenureMonths,
        String purpose,
        LoanStatus status,
        OffsetDateTime createdAt) {
}
