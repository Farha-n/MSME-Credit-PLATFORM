package com.msme.platform.loan;

import com.msme.platform.scoring.RiskCategory;

public record LoanDecisionResponse(
        Long loanApplicationId,
        Integer score,
        RiskCategory riskCategory,
        DecisionOutcome outcome,
        DecisionReasonCode reasonCode,
        String notes) {
}
