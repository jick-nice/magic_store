package com.magicstore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.magicstore.entity.Orders;

@Repository
public interface OrderRepository extends JpaRepository<Orders, Long> {
    // 基本查询方法
    Page<Orders> findByUserId(Long userId, Pageable pageable);
    
    // 按类型查询
    @Query("SELECT o FROM Orders o WHERE o.userId = :userId AND (:orderType IS NULL OR o.orderType = :orderType)")
    Page<Orders> findByUserIdAndOrderType(
        @Param("userId") Long userId, 
        @Param("orderType") Orders.OrderType orderType, 
        Pageable pageable
    );
    
    // 查找子订单
    List<Orders> findByParentOrderId(Long parentOrderId);
    
    // 按订单号查询
    Optional<Orders> findByOrderNo(String orderNo);
    
    // 按订单号查询（包含订单项）
    @Query("SELECT o FROM Orders o LEFT JOIN FETCH o.orderItems WHERE o.orderNo = :orderNo")
    Optional<Orders> findByOrderNoWithItems(@Param("orderNo") String orderNo);
} 