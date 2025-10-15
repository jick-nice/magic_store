package com.magicstore.repository;

import com.magicstore.entity.SettlementTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementTransactionRepository extends JpaRepository<SettlementTransaction, Long> {
    List<SettlementTransaction> findBySettlementId(Long settlementId);
} 