package com.magicstore.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.magicstore.entity.Orders;
import com.magicstore.entity.OrderItems;
import com.magicstore.repository.OrderRepository;
import com.magicstore.entity.User;
import com.magicstore.repository.UserRepository;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.ArrayList;

@RestController
@RequestMapping("/orders")
public class OrderController {
    
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> getOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

            PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
            
            Page<Orders> ordersPage;
            if (type != null && !type.isEmpty()) {
                ordersPage = orderRepository.findByUserIdAndOrderType(
                    user.getId(), 
                    Orders.OrderType.valueOf(type.toUpperCase()),
                    pageRequest
                );
            } else {
                ordersPage = orderRepository.findByUserIdAndOrderType(
                    user.getId(), 
                    Orders.OrderType.MASTER,
                    pageRequest
                );
            }
            
            Page<OrderDTO> orderDTOs = ordersPage.map(this::convertToDTO);
            
            return ResponseEntity.ok(orderDTOs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("获取订单列表失败: " + e.getMessage());
        }
    }

    private OrderDTO convertToDTO(Orders order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus().name());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setPayType(order.getPayType());
        
        List<OrderItemDTO> allItems = new ArrayList<>();
        
        allItems.addAll(order.getOrderItems().stream()
            .map(this::convertToItemDTO)
            .collect(Collectors.toList()));
            
        List<Orders> subOrders = orderRepository.findByParentOrderId(order.getId());
        for (Orders subOrder : subOrders) {
            allItems.addAll(subOrder.getOrderItems().stream()
                .map(this::convertToItemDTO)
                .collect(Collectors.toList()));
        }
        
        dto.setOrderItems(allItems);
        return dto;
    }

    private OrderItemDTO convertToItemDTO(OrderItems item) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(item.getId());
        dto.setProductId(item.getProductId());
        dto.setProductName(item.getProductName());
        dto.setQuantity(item.getQuantity());
        dto.setPrice(item.getPrice());
        dto.setProductImage(item.getProductImage());
        return dto;
    }

    @Data
    public static class OrderDTO {
        private Long id;
        private String orderNo;
        private BigDecimal totalAmount;
        private String status;
        private LocalDateTime createdAt;
        private String payType;
        private List<OrderItemDTO> orderItems;
    }

    @Data
    public static class OrderItemDTO {
        private Long id;
        private Long productId;
        private String productName;
        private Integer quantity;
        private BigDecimal price;
        private String productImage;
    }
} 