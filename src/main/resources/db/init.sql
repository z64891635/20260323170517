-- =============================================
-- 商城系统数据库初始化脚本
-- =============================================

CREATE DATABASE IF NOT EXISTS mall_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mall_db;

-- 用户表
DROP TABLE IF EXISTS `mall_user`;
CREATE TABLE `mall_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(200) NOT NULL COMMENT '密码（BCrypt加密）',
    `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar`      VARCHAR(500) DEFAULT NULL COMMENT '头像',
    `gender`      TINYINT      DEFAULT 0 COMMENT '性别 0:未知 1:男 2:女',
    `role`        TINYINT      DEFAULT 0 COMMENT '角色 0:普通用户 1:管理员',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    `create_time` DATETIME     DEFAULT NULL COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT NULL COMMENT '更新时间',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除 0:正常 1:删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 分类表
DROP TABLE IF EXISTS `mall_category`;
CREATE TABLE `mall_category` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name`        VARCHAR(50)  NOT NULL COMMENT '分类名称',
    `parent_id`   BIGINT       DEFAULT 0 COMMENT '父分类ID 0:顶级分类',
    `icon`        VARCHAR(200) DEFAULT NULL COMMENT '分类图标',
    `image`       VARCHAR(500) DEFAULT NULL COMMENT '分类图片',
    `sort`        INT          DEFAULT 0 COMMENT '排序（升序）',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    `create_time` DATETIME     DEFAULT NULL COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT NULL COMMENT '更新时间',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
DROP TABLE IF EXISTS `mall_product`;
CREATE TABLE `mall_product` (
    `id`             BIGINT         NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `name`           VARCHAR(200)   NOT NULL COMMENT '商品名称',
    `subtitle`       VARCHAR(500)   DEFAULT NULL COMMENT '商品简介',
    `category_id`    BIGINT         DEFAULT NULL COMMENT '分类ID',
    `main_image`     VARCHAR(500)   DEFAULT NULL COMMENT '主图',
    `sub_images`     TEXT           DEFAULT NULL COMMENT '副图（JSON）',
    `detail`         LONGTEXT       DEFAULT NULL COMMENT '商品详情',
    `price`          DECIMAL(10,2)  NOT NULL COMMENT '价格',
    `original_price` DECIMAL(10,2)  DEFAULT NULL COMMENT '原价',
    `stock`          INT            DEFAULT 0 COMMENT '库存',
    `sales`          INT            DEFAULT 0 COMMENT '销量',
    `status`         TINYINT        DEFAULT 1 COMMENT '状态 0:下架 1:上架',
    `create_time`    DATETIME       DEFAULT NULL COMMENT '创建时间',
    `update_time`    DATETIME       DEFAULT NULL COMMENT '更新时间',
    `deleted`        TINYINT        DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 购物车表
DROP TABLE IF EXISTS `mall_cart`;
CREATE TABLE `mall_cart` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
    `user_id`     BIGINT   NOT NULL COMMENT '用户ID',
    `product_id`  BIGINT   NOT NULL COMMENT '商品ID',
    `quantity`    INT      NOT NULL DEFAULT 1 COMMENT '数量',
    `selected`    TINYINT  DEFAULT 1 COMMENT '是否选中 0:未选中 1:选中',
    `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 收货地址表
DROP TABLE IF EXISTS `mall_address`;
CREATE TABLE `mall_address` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '地址ID',
    `user_id`       BIGINT       NOT NULL COMMENT '用户ID',
    `receiver_name` VARCHAR(50)  NOT NULL COMMENT '收货人',
    `receiver_phone`VARCHAR(20)  NOT NULL COMMENT '收货人手机',
    `province`      VARCHAR(50)  NOT NULL COMMENT '省份',
    `city`          VARCHAR(50)  NOT NULL COMMENT '城市',
    `district`      VARCHAR(50)  NOT NULL COMMENT '区/县',
    `detail`        VARCHAR(200) NOT NULL COMMENT '详细地址',
    `is_default`    TINYINT      DEFAULT 0 COMMENT '是否默认 0:否 1:是',
    `create_time`   DATETIME     DEFAULT NULL COMMENT '创建时间',
    `update_time`   DATETIME     DEFAULT NULL COMMENT '更新时间',
    `deleted`       TINYINT      DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- 订单表
DROP TABLE IF EXISTS `mall_order`;
CREATE TABLE `mall_order` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no`       VARCHAR(50)   NOT NULL COMMENT '订单编号',
    `user_id`        BIGINT        NOT NULL COMMENT '用户ID',
    `address_id`     BIGINT        NOT NULL COMMENT '收货地址ID',
    `total_amount`   DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    `pay_amount`     DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    `freight_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '运费',
    `pay_type`       TINYINT       DEFAULT 1 COMMENT '支付方式 1:微信 2:支付宝 3:银行卡',
    `pay_time`       DATETIME      DEFAULT NULL COMMENT '支付时间',
    `status`         TINYINT       DEFAULT 0 COMMENT '0:待付款 1:待发货 2:待收货 3:已完成 4:已取消 5:退款中 6:已退款',
    `remark`         VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`    DATETIME      DEFAULT NULL COMMENT '创建时间',
    `update_time`    DATETIME      DEFAULT NULL COMMENT '更新时间',
    `deleted`        TINYINT       DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单详情表
DROP TABLE IF EXISTS `mall_order_item`;
CREATE TABLE `mall_order_item` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '详情ID',
    `order_id`      BIGINT        NOT NULL COMMENT '订单ID',
    `order_no`      VARCHAR(50)   NOT NULL COMMENT '订单编号',
    `product_id`    BIGINT        NOT NULL COMMENT '商品ID',
    `product_name`  VARCHAR(200)  NOT NULL COMMENT '商品名称（快照）',
    `product_image` VARCHAR(500)  DEFAULT NULL COMMENT '商品图片（快照）',
    `unit_price`    DECIMAL(10,2) NOT NULL COMMENT '单价（快照）',
    `quantity`      INT           NOT NULL COMMENT '数量',
    `total_price`   DECIMAL(10,2) NOT NULL COMMENT '小计',
    `create_time`   DATETIME      DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单详情表';

-- =============================================
-- Sprint 2: 商品评价模块
-- =============================================

-- 评价表
DROP TABLE IF EXISTS `mall_review`;
CREATE TABLE `mall_review` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '评价ID',
    `user_id`     BIGINT        NOT NULL COMMENT '用户ID',
    `order_id`    BIGINT        NOT NULL COMMENT '订单ID',
    `product_id`  BIGINT        NOT NULL COMMENT '商品ID',
    `rating`      TINYINT       NOT NULL DEFAULT 5 COMMENT '评分 1-5星',
    `content`     VARCHAR(500)  NOT NULL COMMENT '评价内容',
    `images`      VARCHAR(1000) DEFAULT NULL COMMENT '评价图片URL，逗号分隔',
    `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '逻辑删除 0=正常 1=删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_product` (`order_id`, `product_id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价表';

-- mall_product 新增评分字段（如已存在则忽略）
ALTER TABLE `mall_product`
    ADD COLUMN IF NOT EXISTS `rating_score` DECIMAL(2,1) NOT NULL DEFAULT 0.0 COMMENT '平均评分(0.0-5.0)',
    ADD COLUMN IF NOT EXISTS `rating_count` INT          NOT NULL DEFAULT 0   COMMENT '评价总数';

-- =============================================
-- 初始化测试数据
-- =============================================

-- 管理员账号（密码: admin123）
INSERT INTO `mall_user` (`username`, `password`, `nickname`, `role`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKqO6l4jRN07o6DjVHqWHLkLbDaq', '管理员', 1, 1);

-- 分类数据
INSERT INTO `mall_category` (`name`, `parent_id`, `sort`, `status`) VALUES
('手机数码', 0, 1, 1),
('电脑办公', 0, 2, 1),
('家用电器', 0, 3, 1),
('服装鞋包', 0, 4, 1),
('食品生鲜', 0, 5, 1);

INSERT INTO `mall_category` (`name`, `parent_id`, `sort`, `status`) VALUES
('手机', 1, 1, 1),
('平板电脑', 1, 2, 1),
('耳机', 1, 3, 1),
('笔记本电脑', 2, 1, 1),
('台式电脑', 2, 2, 1),
('电视', 3, 1, 1),
('冰箱', 3, 2, 1);

-- 商品数据
INSERT INTO `mall_product` (`name`, `subtitle`, `category_id`, `price`, `original_price`, `stock`, `sales`, `status`) VALUES
('Apple iPhone 15 Pro Max 256GB', '支持 ProRes 视频 | 钛金属边框', 6, 9999.00, 10999.00, 500, 1200, 1),
('Xiaomi 14 Ultra 512GB', '徕卡光学影像 | 骁龙8 Gen3', 6, 6499.00, 6999.00, 300, 800, 1),
('华为 MatePad Pro 13.2英寸', 'OLED柔性屏 | 二合一办公', 7, 4999.00, 5299.00, 200, 450, 1),
('Sony WH-1000XM5 降噪耳机', '业界顶级降噪 | 30小时续航', 8, 2199.00, 2499.00, 150, 600, 1),
('MacBook Pro 14英寸 M3 Pro', 'Apple M3 Pro | 18GB内存 | 512GB', 9, 14999.00, 15999.00, 100, 300, 1),
('海尔 BCD-516WDPD 冰箱', '516升 | 对开门 | 风冷无霜', 13, 3299.00, 3599.00, 80, 200, 1);
