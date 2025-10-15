// SecondHandProductRepository.java
package com.magicstore.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.magicstore.entity.SecondHandProduct;
import com.magicstore.entity.SecondHandProduct.Status;

@Repository
public interface SecondHandProductRepository extends JpaRepository<SecondHandProduct, Long> {
    // 基础查询方法 - 用于购物车功能和基本CRUD
    // findById, save, delete 由 JpaRepository 提供

    // 闲置物品列表查询 - 方法名要和 Controller 中的调用保持一致
    Page<SecondHandProduct> findByTypeId(Long typeId, Pageable pageable);
    
    // 按用户ID查询
    Page<SecondHandProduct> findByUserId(Long userId, Pageable pageable);
    
    // 按类型和状态查询
    Page<SecondHandProduct> findByTypeIdAndStatus(Long typeId, Status status, Pageable pageable);

    // 按类型和成色查询
    Page<SecondHandProduct> findByTypeIdAndCondition(Long typeId, SecondHandProduct.Condition condition, Pageable pageable);

    @Query("SELECT p FROM SecondHandProduct p WHERE p.type.id = :typeId")
    List<SecondHandProduct> findByTypeId(@Param("typeId") Long typeId);

    List<SecondHandProduct> findByUserId(Long userId);

    //新的查询方法
    Page<SecondHandProduct> findByTypeIdAndStatusAndCondition(
        Long typeId, 
        SecondHandProduct.Status status, 
        SecondHandProduct.Condition condition, 
        Pageable pageable
    );

    Page<SecondHandProduct> findByNameContainingAndStatus(String name, SecondHandProduct.Status status, Pageable pageable);
    Page<SecondHandProduct> findByStatus(SecondHandProduct.Status status, Pageable pageable);

    //新的查询方法，排除当前用户的商品
    Page<SecondHandProduct> findByTypeIdAndUserIdNot(Long typeId, Long userId, Pageable pageable);

    //新的查询方法，排除当前用户的商品且只返回激活状态的商品
    Page<SecondHandProduct> findByTypeIdAndUserIdNotAndStatus(
        Long typeId, 
        Long userId, 
        SecondHandProduct.Status status, 
        Pageable pageable);
}