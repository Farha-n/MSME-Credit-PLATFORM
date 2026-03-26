package com.msme.platform.msme;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record MsmeProfileUpsertRequest(
        @NotBlank String businessName,
        @NotBlank String registrationNumber,
        @NotBlank String sector,
        @NotNull @DecimalMin("0.01") BigDecimal monthlyRevenue) {
}
