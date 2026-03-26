package com.msme.platform.transaction;

import com.msme.platform.msme.MsmeProfileEntity;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
    Page<TransactionEntity> findByMsmeProfile(MsmeProfileEntity profile, Pageable pageable);

    List<TransactionEntity> findByMsmeProfileAndTransactionDateBetween(
            MsmeProfileEntity profile,
            LocalDate start,
            LocalDate end);
}
