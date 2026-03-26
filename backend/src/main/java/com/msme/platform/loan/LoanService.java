package com.msme.platform.loan;

import com.msme.platform.common.api.PagedResponse;
import com.msme.platform.common.exception.BadRequestException;
import com.msme.platform.common.exception.ResourceNotFoundException;
import com.msme.platform.msme.MsmeService;
import com.msme.platform.scoring.ScoreSnapshotEntity;
import com.msme.platform.scoring.ScoreSnapshotRepository;
import com.msme.platform.scoring.ScoringResult;
import com.msme.platform.scoring.ScoringService;
import com.msme.platform.transaction.TransactionService;
import com.msme.platform.user.UserEntity;
import com.msme.platform.user.UserRole;
import com.msme.platform.user.UserService;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanApplicationRepository loanApplicationRepository;
    private final LoanDecisionRepository loanDecisionRepository;
    private final ScoreSnapshotRepository scoreSnapshotRepository;
    private final MsmeService msmeService;
    private final UserService userService;
    private final TransactionService transactionService;
    private final ScoringService scoringService;
    private final DecisionPolicyService decisionPolicyService;

    @SuppressWarnings("null")
    public LoanApplicationResponse create(@NonNull LoanApplicationCreateRequest request, Authentication authentication) {
        UserEntity user = userService.getCurrentUser(authentication);
        Long msmeProfileId = request.msmeProfileId();
        var profile = msmeService.loadAuthorizedProfile(msmeProfileId, user);

        LoanApplicationEntity loan = new LoanApplicationEntity();
        loan.setMsmeProfile(profile);
        loan.setRequestedAmount(request.requestedAmount());
        loan.setTenureMonths(request.tenureMonths());
        loan.setPurpose(request.purpose());

        return toLoanResponse(loanApplicationRepository.save(loan));
    }

    public PagedResponse<LoanApplicationResponse> listByProfile(
            @NonNull Long profileId,
            int page,
            int size,
            Authentication authentication) {
        UserEntity user = userService.getCurrentUser(authentication);
        var profile = msmeService.loadAuthorizedProfile(profileId, user);

        Page<LoanApplicationEntity> loanPage = loanApplicationRepository.findByMsmeProfile(profile, PageRequest.of(page, size));
        return new PagedResponse<>(
                loanPage.map(this::toLoanResponse).getContent(),
                loanPage.getNumber(),
                loanPage.getSize(),
                loanPage.getTotalElements(),
                loanPage.getTotalPages());
    }

    @Transactional
        public LoanDecisionResponse evaluate(@NonNull Long loanApplicationId, Authentication authentication) {
        UserEntity user = userService.getCurrentUser(authentication);
        if (user.getRole() != UserRole.ADMIN && user.getRole() != UserRole.LOAN_OFFICER) {
            throw new BadRequestException("Only admin or loan officer can evaluate loans");
        }

        LoanApplicationEntity loan = loanApplicationRepository.findById(loanApplicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));

        if (loan.getStatus() == LoanStatus.DECIDED) {
            throw new BadRequestException("Loan already evaluated");
        }

        Long profileId = Objects.requireNonNull(loan.getMsmeProfile().getId(), "Profile id must not be null");
        List<com.msme.platform.transaction.TransactionEntity> recentTransactions =
                transactionService.listRecentTransactions(profileId, 6, authentication);

        ScoringResult result = scoringService.calculateScore(loan.getMsmeProfile(), recentTransactions);
        ScoreSnapshotEntity snapshot = new ScoreSnapshotEntity();
        snapshot.setLoanApplication(loan);
        snapshot.setScore(result.score());
        snapshot.setRiskCategory(result.riskCategory());
        snapshot.setTransactionVolumeScore(result.transactionVolumeScore());
        snapshot.setRevenueConsistencyScore(result.revenueConsistencyScore());
        snapshot.setRiskPenalty(result.riskPenalty());
        snapshot.setSummary(result.summary());
        scoreSnapshotRepository.save(snapshot);

        DecisionPolicyService.DecisionProposal proposal = decisionPolicyService.decide(result);
        LoanDecisionEntity decision = new LoanDecisionEntity();
        decision.setLoanApplication(loan);
        decision.setOutcome(proposal.outcome());
        decision.setReasonCode(proposal.reasonCode());
        decision.setNotes(proposal.notes());
        loanDecisionRepository.save(decision);

        loan.setStatus(LoanStatus.DECIDED);
        loan.setDecision(decision);
        loanApplicationRepository.save(loan);

        log.info("Evaluated loan={} score={} outcome={} reason={}", loanApplicationId, result.score(), proposal.outcome(), proposal.reasonCode());

        return new LoanDecisionResponse(
                loan.getId(),
                result.score(),
                result.riskCategory(),
                proposal.outcome(),
                proposal.reasonCode(),
                proposal.notes());
    }

        public LoanDecisionResponse getDecision(@NonNull Long loanApplicationId, Authentication authentication) {
        UserEntity user = userService.getCurrentUser(authentication);
        LoanApplicationEntity loan = loanApplicationRepository.findById(loanApplicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));

        Long profileId = Objects.requireNonNull(loan.getMsmeProfile().getId(), "Profile id must not be null");
        msmeService.loadAuthorizedProfile(profileId, user);

        LoanDecisionEntity decision = loanDecisionRepository.findByLoanApplicationId(loanApplicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan decision not found"));

        ScoreSnapshotEntity latestSnapshot = scoreSnapshotRepository
                .findByLoanApplicationOrderByCreatedAtDesc(loan)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Score snapshot not found"));

        return new LoanDecisionResponse(
                loanApplicationId,
                latestSnapshot.getScore(),
                latestSnapshot.getRiskCategory(),
                decision.getOutcome(),
                decision.getReasonCode(),
                decision.getNotes());
    }

    private LoanApplicationResponse toLoanResponse(LoanApplicationEntity loan) {
        return new LoanApplicationResponse(
                loan.getId(),
                loan.getMsmeProfile().getId(),
                loan.getRequestedAmount(),
                loan.getTenureMonths(),
                loan.getPurpose(),
                loan.getStatus(),
                loan.getCreatedAt());
    }
}
