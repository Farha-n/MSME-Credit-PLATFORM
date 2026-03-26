package com.msme.platform.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(
        Long id,
        Long msmeProfileId,
        BigDecimal amount,
        TransactionType type,
        LocalDate date) {
}
