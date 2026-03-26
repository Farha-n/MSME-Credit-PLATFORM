package com.msme.platform.msme;

import java.math.BigDecimal;

public record MsmeProfileResponse(
        Long id,
        String businessName,
        String registrationNumber,
        String sector,
        BigDecimal monthlyRevenue,
        Long ownerUserId) {
}
