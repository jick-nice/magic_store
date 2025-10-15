package com.magicstore.repository;

import com.magicstore.entity.VerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode, Long> {
    Optional<VerificationCode> findByEmailAndCodeAndUsedFalse(String email, String code);
    Optional<VerificationCode> findByEmailAndUsedFalse(String email);
    List<VerificationCode> findAllByEmailAndUsedFalse(String email);

    @Modifying
    @Transactional
    void deleteByEmailAndExpiryDateBefore(String email, LocalDateTime dateTime);
}
