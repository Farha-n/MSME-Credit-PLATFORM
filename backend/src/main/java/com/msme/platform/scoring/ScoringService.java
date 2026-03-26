package com.msme.platform.scoring;

import com.msme.platform.msme.MsmeProfileEntity;
import com.msme.platform.transaction.TransactionEntity;
import com.msme.platform.transaction.TransactionType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ScoringService {

    public ScoringResult calculateScore(MsmeProfileEntity profile, List<TransactionEntity> transactions) {
        if (transactions.isEmpty()) {
            return new ScoringResult(
                    20,
                    RiskCategory.HIGH,
                    0,
                    0,
                    15,
                    true,
                    true,
                    "No transaction history available");
        }

        int transactionVolumeScore = Math.min(35, transactions.size() * 2);

        Map<YearMonth, BigDecimal> monthlyCredits = transactions.stream()
                .filter(t -> t.getType() == TransactionType.CREDIT)
                .collect(Collectors.groupingBy(
                        t -> YearMonth.from(t.getTransactionDate()),
                        Collectors.reducing(BigDecimal.ZERO, TransactionEntity::getAmount, BigDecimal::add)));

        int activeMonths = monthlyCredits.size();
        BigDecimal totalCredits = monthlyCredits.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avgMonthlyCredits = activeMonths == 0
                ? BigDecimal.ZERO
                : totalCredits.divide(BigDecimal.valueOf(activeMonths), 2, RoundingMode.HALF_UP);

        BigDecimal monthlyRevenue = profile.getMonthlyRevenue();
        BigDecimal consistencyRatio = monthlyRevenue.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : avgMonthlyCredits.divide(monthlyRevenue, 2, RoundingMode.HALF_UP);

        int revenueConsistencyScore = Math.min(35, Math.max(0, consistencyRatio.multiply(BigDecimal.valueOf(35)).intValue()));

        int riskPenalty = 0;
        boolean insufficientHistory = activeMonths < 3;
        if (insufficientHistory) {
            riskPenalty += 15;
        }

        boolean lowRevenueSignal = consistencyRatio.compareTo(BigDecimal.valueOf(0.6)) < 0;
        if (lowRevenueSignal) {
            riskPenalty += 10;
        }

        int rawScore = 30 + transactionVolumeScore + revenueConsistencyScore - riskPenalty;
        int finalScore = Math.max(0, Math.min(100, rawScore));

        RiskCategory riskCategory = mapRiskCategory(finalScore);
        String summary = "activeMonths=" + activeMonths
                + ", avgMonthlyCredits=" + avgMonthlyCredits
                + ", consistencyRatio=" + consistencyRatio;

        log.info("Scoring profile={} score={} risk={}", profile.getId(), finalScore, riskCategory);
        return new ScoringResult(
                finalScore,
                riskCategory,
                transactionVolumeScore,
                revenueConsistencyScore,
                riskPenalty,
                insufficientHistory,
                lowRevenueSignal,
                summary);
    }

    public RiskCategory mapRiskCategory(int score) {
        if (score >= 75) {
            return RiskCategory.LOW;
        }
        if (score >= 50) {
            return RiskCategory.MEDIUM;
        }
        return RiskCategory.HIGH;
    }
}
