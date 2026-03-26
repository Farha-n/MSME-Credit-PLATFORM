package com.msme.platform.loan;

import com.msme.platform.scoring.RiskCategory;
import com.msme.platform.scoring.ScoringResult;
import org.springframework.stereotype.Service;

@Service
public class DecisionPolicyService {

    public DecisionProposal decide(ScoringResult result) {
        if (result.insufficientHistory()) {
            return new DecisionProposal(
                    DecisionOutcome.REJECT,
                    DecisionReasonCode.INSUFFICIENT_HISTORY,
                    "Rejected due to insufficient transaction history");
        }

        if (result.score() >= 75 && result.riskCategory() == RiskCategory.LOW) {
            return new DecisionProposal(
                    DecisionOutcome.APPROVE,
                    DecisionReasonCode.APPROVED_PROFILE,
                    "Approved based on stable credit behavior");
        }

        if (result.score() < 45 || result.riskCategory() == RiskCategory.HIGH) {
            return new DecisionProposal(
                    DecisionOutcome.REJECT,
                    DecisionReasonCode.HIGH_RISK,
                    "Rejected due to high risk score");
        }

        if (result.lowRevenueSignal()) {
            return new DecisionProposal(
                    DecisionOutcome.MANUAL_REVIEW,
                    DecisionReasonCode.LOW_REVENUE,
                    "Manual review required due to weak revenue consistency");
        }

        return new DecisionProposal(
                DecisionOutcome.MANUAL_REVIEW,
                DecisionReasonCode.HIGH_RISK,
                "Manual review required due to mixed risk indicators");
    }

    public record DecisionProposal(
            DecisionOutcome outcome,
            DecisionReasonCode reasonCode,
            String notes) {
    }
}
