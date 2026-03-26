package com.msme.platform.loan;

import com.msme.platform.scoring.RiskCategory;
import com.msme.platform.scoring.ScoringResult;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class DecisionPolicyServiceTest {

    private final DecisionPolicyService policyService = new DecisionPolicyService();

    @Test
    void shouldRejectForInsufficientHistory() {
        ScoringResult input = new ScoringResult(40, RiskCategory.HIGH, 5, 10, 15, true, true, "weak history");

        var decision = policyService.decide(input);

        Assertions.assertEquals(DecisionOutcome.REJECT, decision.outcome());
        Assertions.assertEquals(DecisionReasonCode.INSUFFICIENT_HISTORY, decision.reasonCode());
    }

    @Test
    void shouldApproveForLowRiskHighScore() {
        ScoringResult input = new ScoringResult(82, RiskCategory.LOW, 25, 30, 0, false, false, "strong profile");

        var decision = policyService.decide(input);

        Assertions.assertEquals(DecisionOutcome.APPROVE, decision.outcome());
        Assertions.assertEquals(DecisionReasonCode.APPROVED_PROFILE, decision.reasonCode());
    }

    @Test
    void shouldManualReviewForLowRevenueSignal() {
        ScoringResult input = new ScoringResult(60, RiskCategory.MEDIUM, 20, 20, 10, false, true, "unstable inflow");

        var decision = policyService.decide(input);

        Assertions.assertEquals(DecisionOutcome.MANUAL_REVIEW, decision.outcome());
        Assertions.assertEquals(DecisionReasonCode.LOW_REVENUE, decision.reasonCode());
    }
}
