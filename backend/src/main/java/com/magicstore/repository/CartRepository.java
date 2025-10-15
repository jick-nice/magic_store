package com.magicstore.repository;

import com.magicstore.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByUserIdAndProductTypeAndProductId(
            Long userId,
            CartItem.ProductType productType,
            Long productId);

    Optional<CartItem> findByUserIdAndProductIdAndProductType(Long userId, Long productId, CartItem.ProductType productType);

    Optional<CartItem> findByUserIdAndId(Long userId, Long id);

    List<CartItem> findByUserId(Long userId);

    void deleteByUserIdAndId(Long userId, Long cartItemId);

    void deleteByUserId(Long userId);

    @Modifying
    @Query("UPDATE CartItem c SET c.quantity = :quantity WHERE c.id = :id AND c.userId = :userId")
    int updateQuantity(@Param("id") Long id, @Param("userId") Long userId, @Param("quantity") Integer quantity);
}