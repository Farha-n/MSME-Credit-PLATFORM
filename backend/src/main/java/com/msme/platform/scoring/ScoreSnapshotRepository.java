package com.msme.platform.scoring;

import com.msme.platform.loan.LoanApplicationEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScoreSnapshotRepository extends JpaRepository<ScoreSnapshotEntity, Long> {
    List<ScoreSnapshotEntity> findByLoanApplicationOrderByCreatedAtDesc(LoanApplicationEntity loanApplication);
}
