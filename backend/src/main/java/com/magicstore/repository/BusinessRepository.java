package com.magicstore.repository;

import com.magicstore.entity.Business;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessRepository extends JpaRepository<Business, Long> {
    boolean existsByUserId(Long userId);
    Business findByUserId(Long userId);
}
