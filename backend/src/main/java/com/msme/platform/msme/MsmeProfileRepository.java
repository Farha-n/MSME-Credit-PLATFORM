package com.msme.platform.msme;

import com.msme.platform.user.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MsmeProfileRepository extends JpaRepository<MsmeProfileEntity, Long> {
    Page<MsmeProfileEntity> findByOwner(UserEntity owner, Pageable pageable);
}
