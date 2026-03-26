package com.msme.platform.loan;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record LoanApplicationCreateRequest(
        @NotNull Long msmeProfileId,
        @NotNull @DecimalMin("1000.0") BigDecimal requestedAmount,
        @NotNull @Min(1) Integer tenureMonths,
        @NotBlank String purpose) {
}
