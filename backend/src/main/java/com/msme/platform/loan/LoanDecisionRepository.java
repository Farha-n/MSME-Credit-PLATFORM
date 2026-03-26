package com.msme.platform.loan;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanDecisionRepository extends JpaRepository<LoanDecisionEntity, Long> {
    Optional<LoanDecisionEntity> findByLoanApplicationId(Long loanApplicationId);
}
