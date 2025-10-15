package com.magicstore.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alipay.api.AlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.magicstore.config.AlipayConfig;
import com.magicstore.entity.CartItem;
import com.magicstore.entity.OrderItems;
import com.magicstore.entity.Orders;
import com.magicstore.entity.PreOrder;
import com.magicstore.entity.Product;
import com.magicstore.entity.Result;
import com.magicstore.entity.SecondHandProduct;
import com.magicstore.entity.SettlementRecord;
import com.magicstore.entity.User;
import com.magicstore.repository.CartRepository;
import com.magicstore.repository.OrderRepository;
import com.magicstore.repository.PreOrderRepository;
import com.magicstore.repository.ProductRepository;
import com.magicstore.repository.SecondHandProductRepository;
import com.magicstore.repository.SettlementRecordRepository;
import com.magicstore.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;

@RestController
@RequestMapping("/pay")
public class PayController {
    private static final Logger logger = LoggerFactory.getLogger(PayController.class);

    @Autowired
    private AlipayClient alipayClient;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SecondHandProductRepository secondHandProductRepository;

    @Autowired
    private PreOrderRepository preOrderRepository;

    @Autowired
    private SettlementRecordRepository settlementRecordRepository;
    // 创建订单请求类
    @Data
    public static class CreateOrderRequest {
        private String receiverName;
        private String receiverPhone;
        private String province;
        private String city;
        private String district;
        private String detailAddress;
        private List<Long> cartItemIds;
    }

    // 订单列表响应类
    @Data
    public static class OrderListResponse {
        private Long id;
        private String orderNo;
        private BigDecimal totalAmount;
        private String status;
        private String receiverName;
        private String receiverPhone;
        private String receiverAddress;
        private LocalDateTime createdAt;
        private List<OrderItemResponse> items;
    }

    @Data
    public static class OrderItemResponse {
        private Long id;
        private String productType;
        private String productName;
        private String productImage;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal subtotal;
    }

    @Data
    public static class PayRequest {
        private String receiverName;
        private String receiverPhone;
        private String province;
        private String city;
        private String district;
        private String detailAddress;
        private List<Long> cartItemIds;
        private String totalAmount;
    }

    @Data
    public static class PreOrderRequest {
        private String receiverName;
        private String receiverPhone;
        private String province;
        private String city;
        private String district;
        private String detailAddress;
        private List<Long> cartItemIds;
        private String totalAmount;
    }

    // 创建订单
    @PostMapping("/orders/create")
    public Result<Map<String, Object>> createOrder(@RequestBody Map<String, String> params) {
        try {
            String orderNo = params.get("orderNo");
            String tradeNo = params.get("tradeNo");

            // 创建订单并获取订单信息
            Orders order = createOrderFromPreOrder(orderNo, tradeNo);
            
            // 构建返回数据
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("hasNormalItems", order.getOrderItems().stream()
                .anyMatch(item -> item.getProductType() == OrderItems.ProductType.NORMAL));
            responseData.put("hasSecondHandItems", order.getOrderItems().stream()
                .anyMatch(item -> item.getProductType() == OrderItems.ProductType.SECOND_HAND));
            
            return Result.success(responseData);
        } catch (Exception e) {
            logger.error("创建订单失败", e);
            return Result.error("创建订单失败：" + e.getMessage());
        }
    }

    // 获取订单列表
    @GetMapping("/orders")
    public ResponseEntity<?> getOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

            PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
            // 使用新的查询方法，传入 null 作为 orderType 参数来获取所有订单
            Page<Orders> ordersPage = orderRepository.findByUserIdAndOrderType(user.getId(), null, pageRequest);
            
            return ResponseEntity.ok(ordersPage);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("获取订单列表失败: " + e.getMessage());
        }
    }

    // 生成订单号
    private String generateOrderNo() {
        return String.format("%s%s",
            LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")),
            String.format("%04d", new Random().nextInt(10000)));
    }

    @PostMapping("/create")
    public Result<String> createPay(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            logger.info("Creating payment with params: {}", params);
            
            // 使用传入的订单号或生成新的
            String orderNo = params.get("orderNo");
            if (orderNo == null || orderNo.isEmpty()) {
                orderNo = generateOrderNo();
            }
            
            // 创建API请求
            AlipayTradePagePayRequest alipayRequest = new AlipayTradePagePayRequest();
            alipayRequest.setReturnUrl(AlipayConfig.RETURN_URL);
            alipayRequest.setNotifyUrl(AlipayConfig.NOTIFY_URL);
            
            // 构建请求参数
            Map<String, Object> bizContent = new HashMap<>();
            bizContent.put("out_trade_no", orderNo);
            bizContent.put("total_amount", params.get("totalAmount"));
            bizContent.put("subject", "商城订单-" + orderNo);
            bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");
            
            // 将业务参数转换为JSON字符串
            String bizContentStr = new ObjectMapper().writeValueAsString(bizContent);
            alipayRequest.setBizContent(bizContentStr);
            
            // 调用SDK获取支付表单
            String form = alipayClient.pageExecute(alipayRequest).getBody();
            logger.info("Generated payment form for order: {}", orderNo);
            
            return Result.success(form);
        } catch (Exception e) {
            logger.error("Payment creation failed", e);
            return Result.error("创建支付订单失败：" + e.getMessage());
        }
    }

    @PostMapping("/notify")
    public String notify(@RequestParam Map<String, String> params) {
        logger.info("收到支付宝异步通知，参数：{}", params);
        try {
            // 验证签名
            boolean signVerified = AlipaySignature.rsaCheckV1(params, 
                AlipayConfig.ALIPAY_PUBLIC_KEY, 
                AlipayConfig.CHARSET, 
                AlipayConfig.SIGN_TYPE);

            logger.info("签名验证结果：{}", signVerified);

            if (signVerified) {
                String orderNo = params.get("out_trade_no");
                String tradeNo = params.get("trade_no");
                String tradeStatus = params.get("trade_status");
                
                logger.info("订单号：{}，支付宝交易号：{}，交易状态：{}", 
                    orderNo, tradeNo, tradeStatus);
                
                if ("TRADE_SUCCESS".equals(tradeStatus)) {
                    try {
                        createOrderFromPreOrder(orderNo, tradeNo);
                        logger.info("订单创建成功");
                        return "success";
                    } catch (Exception e) {
                        logger.error("订单创建失败", e);
                        return "fail";
                    }
                }
            }
            return "fail";
        } catch (Exception e) {
            logger.error("支付回调处理失败", e);
            return "fail";
        }
    }

    @GetMapping("/success")
    public String handlePaymentSuccess(@RequestParam Map<String, String> params) {
        // 同步跳转只用于页面展示，不处理业务逻辑
        return String.format("""
            <html>
            <head>
                <title>支付成功</title>
                <script>
                    // 跳转到前端的支付成功页面
                    window.location.href = '/pay/success?orderNo=%s&amount=%s';
                </script>
            </head>
            </html>
            """, params.get("out_trade_no"), params.get("total_amount"));
    }

    @PostMapping("/preorder")
    public Result<Map<String, String>> createPreOrder(@RequestBody PreOrderRequest request) {
        try {
            // 生成订单号
            String orderNo = generateOrderNo();
            
            // 创建预订单并保存到数据库
            PreOrder preOrder = new PreOrder();
            preOrder.setOrderNo(orderNo);
            preOrder.setReceiverName(request.getReceiverName());
            preOrder.setReceiverPhone(request.getReceiverPhone());
            preOrder.setProvince(request.getProvince());
            preOrder.setCity(request.getCity());
            preOrder.setDistrict(request.getDistrict());
            preOrder.setDetailAddress(request.getDetailAddress());
            preOrder.setCartItemIds(request.getCartItemIds());
            preOrder.setTotalAmount(new BigDecimal(request.getTotalAmount()));
            preOrder.setStatus(PreOrder.PreOrderStatus.PENDING);
            preOrder.setCreatedAt(LocalDateTime.now());
            
            preOrderRepository.save(preOrder);
            
            return Result.success(Map.of("orderNo", orderNo));
        } catch (Exception e) {
            logger.error("创建预订单失败", e);
            return Result.error("创建预订单失败：" + e.getMessage());
        }
    }

    private Orders createOrderFromPreOrder(String orderNo, String tradeNo) {
        try {
            PreOrder preOrder = preOrderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("预订单不存在"));
            
            logger.info("预订单状态检查 - 订单号: {}, 当前状态: {}", orderNo, preOrder.getStatus());
            
            // 如果预订单已完成，说明订单已创建，直接返回已存在的订单
            if (preOrder.getStatus() == PreOrder.PreOrderStatus.COMPLETED) {
                return orderRepository.findByOrderNo(orderNo)
                    .orElseThrow(() -> new RuntimeException("订单不存在"));
            }
            
            if (preOrder.getStatus() != PreOrder.PreOrderStatus.PENDING) {
                String errorMsg = String.format("预订单状态异常: 当前状态=%s, 期望状态=%s", 
                    preOrder.getStatus(), PreOrder.PreOrderStatus.PENDING);
                logger.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }

            // 获取购物车项目
            List<CartItem> cartItems = cartRepository.findAllById(preOrder.getCartItemIds());
            if (cartItems.isEmpty()) {
                throw new RuntimeException("购物车项目不存在");
            }

            User user = userRepository.findById(cartItems.get(0).getUserId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 创建主订单
            Orders masterOrder = createMasterOrder(preOrder, user, tradeNo);
            orderRepository.save(masterOrder);
            
            // 按商品类型分组
            Map<OrderItems.ProductType, List<CartItem>> groupedItems = cartItems.stream()
                .collect(Collectors.groupingBy(item -> 
                    item.getProductType() == CartItem.ProductType.NORMAL ? 
                    OrderItems.ProductType.NORMAL : OrderItems.ProductType.SECOND_HAND));

            // 创建子订单
            if (groupedItems.containsKey(OrderItems.ProductType.NORMAL)) {
                createSubOrder(masterOrder, groupedItems.get(OrderItems.ProductType.NORMAL), 
                    Orders.OrderType.NORMAL, preOrder);
            }

            if (groupedItems.containsKey(OrderItems.ProductType.SECOND_HAND)) {
                Orders secondHandOrder = createSubOrder(masterOrder, 
                    groupedItems.get(OrderItems.ProductType.SECOND_HAND), 
                    Orders.OrderType.SECOND_HAND, preOrder);
                
                // 为二手商品创建结算记录
                createSettlementRecords(secondHandOrder);

                // 更新二手商品状态为已售出
                List<CartItem> secondHandItems = groupedItems.get(OrderItems.ProductType.SECOND_HAND);
                for (CartItem item : secondHandItems) {
                    try {
                        SecondHandProduct product = secondHandProductRepository.findById(item.getProductId())
                            .orElseThrow(() -> new RuntimeException("二手商品不存在"));
                        logger.info("Updating second-hand product status: ID={}, Current Status={}", 
                            product.getId(), product.getStatus());
                        
                        product.setStatus(SecondHandProduct.Status.SOLD);
                        SecondHandProduct savedProduct = secondHandProductRepository.save(product);
                        
                        logger.info("Second-hand product status updated: ID={}, New Status={}", 
                            savedProduct.getId(), savedProduct.getStatus());
                    } catch (Exception e) {
                        logger.error("Failed to update second-hand product status: productId={}, error={}", 
                            item.getProductId(), e.getMessage(), e);
                        throw e;
                    }
                }
            }

            // 更新预订单状态
            preOrder.setStatus(PreOrder.PreOrderStatus.COMPLETED);
            preOrderRepository.save(preOrder);
            
            // 清理购物车
            cartRepository.deleteAllById(preOrder.getCartItemIds());

            return masterOrder; // 返回创建的主订单
        } catch (Exception e) {
            logger.error("创建订单失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建订单失败: " + e.getMessage());
        }
    }

    private Orders createMasterOrder(PreOrder preOrder, User user, String tradeNo) {
        Orders masterOrder = new Orders();
        masterOrder.setUserId(user.getId());
        masterOrder.setOrderNo(preOrder.getOrderNo());
        masterOrder.setTradeNo(tradeNo);
        masterOrder.setOrderType(Orders.OrderType.MASTER);
        masterOrder.setStatus(Orders.OrderStatus.PAID);
        masterOrder.setTotalAmount(preOrder.getTotalAmount());
        masterOrder.setReceiverName(preOrder.getReceiverName());
        masterOrder.setReceiverPhone(preOrder.getReceiverPhone());
        masterOrder.setProvince(preOrder.getProvince());
        masterOrder.setCity(preOrder.getCity());
        masterOrder.setDistrict(preOrder.getDistrict());
        masterOrder.setDetailAddress(preOrder.getDetailAddress());
        masterOrder.setReceiverAddress(String.format("%s%s%s%s", 
            preOrder.getProvince(), 
            preOrder.getCity(), 
            preOrder.getDistrict(), 
            preOrder.getDetailAddress()));
        
        LocalDateTime now = LocalDateTime.now();
        masterOrder.setCreatedAt(now);
        masterOrder.setUpdatedAt(now);
        masterOrder.setPayTime(now);
        
        return masterOrder;
    }

    private Orders createSubOrder(Orders masterOrder, List<CartItem> items, 
        Orders.OrderType orderType, PreOrder preOrder) {
        
        Orders subOrder = new Orders();
        subOrder.setUserId(masterOrder.getUserId());
        subOrder.setOrderNo(masterOrder.getOrderNo() + "_" + orderType.name().toLowerCase());
        subOrder.setTradeNo(masterOrder.getTradeNo());
        subOrder.setParentOrderId(masterOrder.getId());
        subOrder.setOrderType(orderType);
        subOrder.setStatus(Orders.OrderStatus.PAID);
        
        // 复制收货信息
        subOrder.setReceiverName(masterOrder.getReceiverName());
        subOrder.setReceiverPhone(masterOrder.getReceiverPhone());
        subOrder.setProvince(masterOrder.getProvince());
        subOrder.setCity(masterOrder.getCity());
        subOrder.setDistrict(masterOrder.getDistrict());
        subOrder.setDetailAddress(masterOrder.getDetailAddress());
        subOrder.setReceiverAddress(masterOrder.getReceiverAddress());
        
        // 设置时间
        subOrder.setCreatedAt(masterOrder.getCreatedAt());
        subOrder.setUpdatedAt(masterOrder.getUpdatedAt());
        subOrder.setPayTime(masterOrder.getPayTime());

        // 计算总金额并创建订单项
        BigDecimal subTotal = BigDecimal.ZERO;
        
        for (CartItem cartItem : items) {
            OrderItems orderItem = createOrderItem(cartItem, subOrder);
            subOrder.addOrderItem(orderItem);
            subTotal = subTotal.add(orderItem.getSubtotal());
        }
        
        // 设置总金额
        subOrder.setTotalAmount(subTotal);
        
        // 保存订单（会级联保存订单项）
        return orderRepository.save(subOrder);
    }

    private OrderItems createOrderItem(CartItem cartItem, Orders order) {
        OrderItems orderItem = new OrderItems();
        orderItem.setOrder(order);
        orderItem.setQuantity(cartItem.getQuantity());
        orderItem.setProductId(cartItem.getProductId());
        orderItem.setProductType(cartItem.getProductType() == CartItem.ProductType.NORMAL ? 
            OrderItems.ProductType.NORMAL : OrderItems.ProductType.SECOND_HAND);
        
        if (cartItem.getProductType() == CartItem.ProductType.NORMAL) {
            Product product = productRepository.findById(cartItem.getProductId())
                .orElseThrow(() -> new RuntimeException("商品不存在"));
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getImageUrl());
            orderItem.setPrice(product.getPrice());
        } else {
            SecondHandProduct product = secondHandProductRepository.findById(cartItem.getProductId())
                .orElseThrow(() -> new RuntimeException("二手商品不存在"));
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getImageUrl());
            orderItem.setPrice(product.getPrice());
            orderItem.setSellerId(product.getUser().getId());
            orderItem.setSettlementStatus(OrderItems.SettlementStatus.PENDING);
            orderItem.setCommissionRate(new BigDecimal("0.10")); // 10%平台佣金
        }
        
        orderItem.setSubtotal(orderItem.getPrice().multiply(new BigDecimal(orderItem.getQuantity())));
        orderItem.setCreatedAt(LocalDateTime.now());
        
        return orderItem;
    }

    //创建结算记录的方法
    private void createSettlementRecords(Orders order) {
        for (OrderItems item : order.getOrderItems()) {
            if (item.getProductType() == OrderItems.ProductType.SECOND_HAND) {
                SettlementRecord settlement = new SettlementRecord();
                settlement.setOrderId(order.getId());
                settlement.setOrderItemId(item.getId());
                settlement.setSellerId(item.getSellerId());
                settlement.setAmount(item.getSubtotal());
                
                // 计算佣金
                BigDecimal commissionAmount = item.getSubtotal()
                    .multiply(item.getCommissionRate())
                    .setScale(2, RoundingMode.HALF_UP);
                
                settlement.setCommissionAmount(commissionAmount);
                settlement.setActualAmount(item.getSubtotal().subtract(commissionAmount));
                settlement.setStatus(SettlementRecord.SettlementStatus.PENDING);
                settlement.setCreatedAt(LocalDateTime.now());
                settlement.setUpdatedAt(LocalDateTime.now());
                
                settlementRecordRepository.save(settlement);
            }
        }
    }
} 