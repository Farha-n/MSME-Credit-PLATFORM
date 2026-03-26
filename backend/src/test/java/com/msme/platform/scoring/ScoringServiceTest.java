package com.msme.platform.scoring;

import com.msme.platform.msme.MsmeProfileEntity;
import com.msme.platform.transaction.TransactionEntity;
import com.msme.platform.transaction.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ScoringServiceTest {

    private final ScoringService scoringService = new ScoringService();

    @Test
    void shouldReturnHighRiskForNoTransactions() {
        MsmeProfileEntity profile = new MsmeProfileEntity();
        profile.setMonthlyRevenue(new BigDecimal("100000"));

        ScoringResult result = scoringService.calculateScore(profile, List.of());

        Assertions.assertEquals(RiskCategory.HIGH, result.riskCategory());
        Assertions.assertTrue(result.insufficientHistory());
        Assertions.assertTrue(result.lowRevenueSignal());
    }

    @Test
    void shouldReturnLowRiskForStrongTransactionPattern() {
        MsmeProfileEntity profile = new MsmeProfileEntity();
        profile.setMonthlyRevenue(new BigDecimal("100000"));

        List<TransactionEntity> transactions = List.of(
                credit("100000", LocalDate.now().minusMonths(3)),
                credit("98000", LocalDate.now().minusMonths(2)),
                credit("102000", LocalDate.now().minusMonths(1)),
                credit("101500", LocalDate.now().minusDays(15)),
                credit("99500", LocalDate.now().minusDays(5)),
                credit("100200", LocalDate.now().minusDays(2)));

        ScoringResult result = scoringService.calculateScore(profile, transactions);

        Assertions.assertTrue(result.score() >= 75);
        Assertions.assertEquals(RiskCategory.LOW, result.riskCategory());
        Assertions.assertFalse(result.insufficientHistory());
    }

    private TransactionEntity credit(String amount, LocalDate date) {
        TransactionEntity tx = new TransactionEntity();
        tx.setAmount(new BigDecimal(amount));
        tx.setType(TransactionType.CREDIT);
        tx.setTransactionDate(date);
        return tx;
    }
}
