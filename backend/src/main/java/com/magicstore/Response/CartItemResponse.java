package com.magicstore.Response;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class CartItemResponse {
    private Long id; // cart_item的id
    private Long productId; // 商品id
    private String productType; // 商品类型
    private Integer quantity; // 数量
    private String name; // 商品名称
    private BigDecimal price; // 商品价格
    private String image; // 商品图片
    private Long sellerId;      // 新增：卖家ID
    private String sellerName;  // 新增：卖家名称
}
