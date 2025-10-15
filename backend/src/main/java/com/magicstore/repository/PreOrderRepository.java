package com.magicstore.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.magicstore.entity.PreOrder;

public interface PreOrderRepository extends JpaRepository<PreOrder, Long> {
    Optional<PreOrder> findByOrderNo(String orderNo);
} 