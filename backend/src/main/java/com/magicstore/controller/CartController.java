package com.magicstore.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.magicstore.Response.CartItemResponse;
import com.magicstore.entity.CartItem;
import com.magicstore.entity.Product;
import com.magicstore.entity.SecondHandProduct;
import com.magicstore.entity.User;
import com.magicstore.repository.CartRepository;
import com.magicstore.repository.ProductRepository;
import com.magicstore.repository.SecondHandProductRepository;
import com.magicstore.repository.UserRepository;
import com.magicstore.security.JwtTokenProvider;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SecondHandProductRepository secondHandProductRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @GetMapping("/items")
    public ResponseEntity<?> getCartItems(@RequestHeader("Authorization") String token) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            List<CartItem> cartItems = cartRepository.findByUserId(user.getId());
            List<CartItemResponse> cartItemDTOs = new ArrayList<>();

            for (CartItem cartItem : cartItems) {
                CartItemResponse dto = new CartItemResponse();
                dto.setId(cartItem.getId());
                dto.setProductId(cartItem.getProductId());
                dto.setProductType(cartItem.getProductType().toString());
                dto.setQuantity(cartItem.getQuantity());

                if (cartItem.getProductType() == CartItem.ProductType.NORMAL) {
                    Product product = productRepository.findById(cartItem.getProductId())
                            .orElseThrow(() -> new RuntimeException("商品不存在"));
                    dto.setName(product.getName());
                    dto.setPrice(product.getPrice());
                    dto.setImage(product.getImageUrl());
                    dto.setSellerId(product.getBusiness().getId());
                    dto.setSellerName(product.getBusiness().getBusinessName());
                } else {
                    SecondHandProduct product = secondHandProductRepository.findById(cartItem.getProductId())
                            .orElseThrow(() -> new RuntimeException("商品不存在"));
                    dto.setName(product.getName());
                    dto.setPrice(product.getPrice());
                    dto.setImage(product.getImageUrl());
                    dto.setSellerId(product.getUser().getId());
                    dto.setSellerName(product.getUser().getUsername());
                }

                cartItemDTOs.add(dto);
            }

            BigDecimal total = cartItemDTOs.stream()
                    .map(item -> item.getPrice().multiply(new BigDecimal(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", cartItemDTOs,
                    "total", total,
                    "message", "获取购物车成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/add")
    @Transactional
    public ResponseEntity<?> addToCart(@Valid @RequestBody AddToCartRequest request,
            @RequestHeader("Authorization") String token) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            CartItem.ProductType productType = CartItem.ProductType.valueOf(request.getProductType().toUpperCase());

            String productName;
            BigDecimal price;
            String productImage;
            Long sellerId;
            
            if (productType == CartItem.ProductType.NORMAL) {
                Product product = productRepository.findById(request.getProductId())
                        .orElseThrow(() -> new RuntimeException("商品不存在"));
                productName = product.getName();
                price = product.getPrice();
                productImage = product.getImageUrl();
                sellerId = product.getBusiness().getId();
            } else {
                SecondHandProduct product = secondHandProductRepository.findById(request.getProductId())
                        .orElseThrow(() -> new RuntimeException("商品不存在"));
                productName = product.getName();
                price = product.getPrice();
                productImage = product.getImageUrl();
                sellerId = product.getUser().getId();
            }

            Optional<CartItem> existingItem = cartRepository
                    .findByUserIdAndProductTypeAndProductId(user.getId(), productType, request.getProductId());

            CartItem cartItem;
            if (existingItem.isPresent()) {
                cartItem = existingItem.get();
                cartItem.setQuantity(cartItem.getQuantity() + request.getQuantity());
            } else {
                cartItem = new CartItem();
                cartItem.setUserId(user.getId());
                cartItem.setProductType(productType);
                cartItem.setProductId(request.getProductId());
                cartItem.setQuantity(request.getQuantity());
                cartItem.setPrice(price);
                cartItem.setProductImage(productImage);
                cartItem.setProductName(productName);
                cartItem.setSellerId(sellerId);
            }

            cartItem = cartRepository.save(cartItem);

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", cartItem,
                    "message", "添加到购物车成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/update/product/{productId}")
    @Transactional
    public ResponseEntity<?> updateCartItemByProductId(
            @PathVariable Long productId,
            @RequestBody @Valid UpdateCartRequest request,
            @RequestHeader("Authorization") String token) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            CartItem cartItem = cartRepository.findByUserIdAndProductIdAndProductType(
                    user.getId(),
                    productId,
                    request.getProductType()).orElseThrow(() -> new RuntimeException("购物车商品不存在"));

            cartItem.setQuantity(request.getQuantity());
            cartItem = cartRepository.save(cartItem);

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "data", cartItem,
                    "message", "更新购物车成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/remove/{id}")
    @Transactional
    public ResponseEntity<?> removeFromCart(@PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            CartItem cartItem = cartRepository.findByUserIdAndId(user.getId(), id)
                    .orElseThrow(() -> new RuntimeException("购物车商品不存在"));

            cartRepository.delete(cartItem);

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/clear")
    @Transactional
    public ResponseEntity<?> clearCart(@RequestHeader("Authorization") String token) {
        try {
            String email = jwtTokenProvider.getUserEmailFromJwtToken(token.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            cartRepository.deleteByUserId(user.getId());

            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "message", "购物车已清空"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Data
    public static class AddToCartRequest {
        @NotNull
        private String productType;
        @NotNull
        private Long productId;
        @NotNull
        private Integer quantity;
    }

    @Data
    public static class UpdateCartRequest {
        @NotNull
        private Integer quantity;
        @NotNull
        private CartItem.ProductType productType;
    }
}