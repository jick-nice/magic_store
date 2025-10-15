-- 清空表数据
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE users;
TRUNCATE TABLE addresses;
TRUNCATE TABLE products;
TRUNCATE TABLE orders;
TRUNCATE TABLE order_items;
TRUNCATE TABLE missions;
TRUNCATE TABLE businesses;
SET FOREIGN_KEY_CHECKS = 1;

-- 插入用户数据 (密码都是 123456 的加密形式)
INSERT INTO users (username, email, phone_number, role, enabled) VALUES
('user1', 'user1@example.com', '13800138001', 'ROLE_USER', TRUE),
('user2', 'user2@example.com', '13800138002', 'ROLE_USER', TRUE),
('business1', 'business1@example.com', '13800138003', 'ROLE_BUSINESS', TRUE),
('business2', 'business2@example.com', '13800138004', 'ROLE_BUSINESS', TRUE),
('admin', 'admin@example.com', '13800138000', 'ROLE_ADMIN', TRUE);


-- 插入商家数据
INSERT INTO businesses (user_id, business_name, business_license, contact_person, contact_phone, address, status) VALUES
(3, '优品商城', 'LICENSE001', '王老板', '13800138003', '广东省深圳市南山区科技园5号', 'APPROVED'),
(4, '精品店铺', 'LICENSE002', '李老板', '13800138004', '广东省深圳市福田区华强北6号', 'APPROVED');

-- 插入商品分类数据
INSERT INTO product_types (name, description) VALUES
('校外小吃', '来自校外的美味小吃'),
('新鲜水果', '新鲜应季的各类水果'),
('即食商品', '即买即食的便利商品'),
('加工饮料', '各类饮品和饮料'),
('生活用品', '日常生活所需用品'),
('运动用品', '运动健身相关用品');

-- 插入示例商品数据
INSERT INTO products (business_id, name, description, price, image_url, type_id, status) VALUES
(1, '炸鸡套餐', '美味炸鸡套餐，含薯条和饮料', 25.00, 'https://example.com/image1.jpg', 1, 'ACTIVE'),
(1, '新鲜草莓', '当季新鲜草莓，500g/盒', 15.00, 'https://example.com/image2.jpg', 2, 'ACTIVE'),
(2, '泡面', '方便面，快速解决饥饿', 5.00, 'https://example.com/image3.jpg', 3, 'ACTIVE'),
(2, '可乐', '冰镇可乐，500ml', 3.50, 'https://example.com/image4.jpg', 4, 'ACTIVE'),
(3, '牙刷', '软毛牙刷，呵护牙龈', 8.00, 'https://example.com/image5.jpg', 5, 'ACTIVE'),
(3, '跳绳', '专业运动跳绳', 20.00, 'https://example.com/image6.jpg', 6, 'ACTIVE');
-- 插入订单数据
INSERT INTO orders (user_id, total_amount, status, created_at) VALUES
(1, 899.97, 'COMPLETED', '2024-01-28 10:00:00'),
(1, 299.99, 'PROCESSING', '2024-01-29 11:00:00'),
(2, 1299.98, 'COMPLETED', '2024-01-27 14:00:00'),
(2, 999.99, 'SHIPPED', '2024-01-29 09:00:00');

-- 插入订单项数据
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(1, 1, 3, 299.99),
(2, 2, 1, 299.99),
(3, 3, 1, 899.99),
(3, 4, 4, 99.99),
(4, 6, 1, 999.99);

-- 插入任务数据
INSERT INTO missions (title, description, points, type, status) VALUES
('新手任务', '完成首次购物', 100, 'NEWBIE', 'ACTIVE'),
('分享任务', '分享商品到社交媒体', 50, 'SHARE', 'ACTIVE'),
('评价任务', '对购买的商品进行评价', 30, 'REVIEW', 'ACTIVE'),
('连续签到', '连续7天签到', 70, 'SIGN_IN', 'ACTIVE'),
('推荐好友', '成功推荐新用户注册', 200, 'REFERRAL', 'ACTIVE');

-- 插入用户任务完成记录
INSERT INTO user_missions (user_id, mission_id, status, completed_at) VALUES
(1, 1, 'COMPLETED', '2024-01-28 15:00:00'),
(1, 2, 'IN_PROGRESS', NULL),
(2, 1, 'COMPLETED', '2024-01-27 16:00:00'),
(2, 3, 'COMPLETED', '2024-01-28 17:00:00');

-- 插入商品评价数据
INSERT INTO product_reviews (user_id, product_id, rating, comment, created_at) VALUES
(1, 1, 5, '魔法水晶球真的很神奇！', '2024-01-28 18:00:00'),
(1, 2, 4, '隐形斗篷效果不错', '2024-01-29 10:00:00'),
(2, 3, 5, '飞天扫帚太棒了！', '2024-01-28 14:00:00'),
(2, 4, 3, '魔法药水效果一般', '2024-01-29 11:00:00');
