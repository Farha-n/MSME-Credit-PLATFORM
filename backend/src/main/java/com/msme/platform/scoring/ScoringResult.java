package com.msme.platform.scoring;

public record ScoringResult(
        int score,
        RiskCategory riskCategory,
        int transactionVolumeScore,
        int revenueConsistencyScore,
        int riskPenalty,
        boolean insufficientHistory,
        boolean lowRevenueSignal,
        String summary) {
}
