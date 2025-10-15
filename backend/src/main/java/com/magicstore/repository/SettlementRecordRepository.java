package com.magicstore.repository;

import com.magicstore.entity.SettlementRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SettlementRecordRepository extends JpaRepository<SettlementRecord, Long> {
    List<SettlementRecord> findBySellerId(Long sellerId);
    List<SettlementRecord> findBySellerIdAndStatus(Long sellerId, SettlementRecord.SettlementStatus status);
} 