package com.msme.platform.loan;

import com.msme.platform.msme.MsmeProfileEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanApplicationRepository extends JpaRepository<LoanApplicationEntity, Long> {
    Page<LoanApplicationEntity> findByMsmeProfile(MsmeProfileEntity profile, Pageable pageable);
}
