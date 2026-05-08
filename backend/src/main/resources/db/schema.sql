SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS operator_online DEFAULT CHARACTER SET utf8mb4 COLLATE=utf8mb4_unicode_ci;
USE operator_online;

SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
    `email` VARCHAR(100) COMMENT '邮箱',
    `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN/USER',
    `real_name` VARCHAR(50) COMMENT '真实姓名',
    `id_card` VARCHAR(20) COMMENT '身份证号',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `package` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '套餐ID',
    `name` VARCHAR(100) NOT NULL COMMENT '套餐名称',
    `price` DECIMAL(10,2) NOT NULL COMMENT '套餐价格',
    `description` TEXT COMMENT '套餐描述',
    `type` VARCHAR(20) NOT NULL COMMENT '套餐类型：手机套餐/宽带套餐',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='套餐表';

CREATE TABLE IF NOT EXISTS `phone_card` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '手机卡ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `phone_number` VARCHAR(20) NOT NULL COMMENT '手机号码',
    `status` VARCHAR(20) NOT NULL DEFAULT '正常' COMMENT '状态：正常/已注销',
    `package_id` BIGINT COMMENT '当前套餐ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_phone_number` (`phone_number`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_package_id` (`package_id`),
    CONSTRAINT `fk_phone_card_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_phone_card_package` FOREIGN KEY (`package_id`) REFERENCES `package` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='手机卡表';

CREATE TABLE IF NOT EXISTS `order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `order_type` VARCHAR(20) NOT NULL COMMENT '订单类型：开卡/销卡/套餐变更/宽带办理',
    `phone_card_id` BIGINT COMMENT '手机卡ID',
    `package_id` BIGINT COMMENT '套餐ID',
    `old_package_id` BIGINT COMMENT '原套餐ID',
    `status` VARCHAR(20) NOT NULL DEFAULT '待审核' COMMENT '状态：待审核/已通过/已拒绝',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_phone_card_id` (`phone_card_id`),
    KEY `idx_package_id` (`package_id`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_order_phone_card` FOREIGN KEY (`phone_card_id`) REFERENCES `phone_card` (`id`),
    CONSTRAINT `fk_order_package` FOREIGN KEY (`package_id`) REFERENCES `package` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

CREATE TABLE IF NOT EXISTS `broadband` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '宽带ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `address` VARCHAR(255) NOT NULL COMMENT '安装地址',
    `package_id` BIGINT NOT NULL COMMENT '套餐ID',
    `status` VARCHAR(20) NOT NULL DEFAULT '待安装' COMMENT '状态：待安装/已安装/已注销',
    `install_time` DATETIME COMMENT '安装时间',
    `real_name` VARCHAR(50) COMMENT '办理人姓名',
    `id_card` VARCHAR(20) COMMENT '办理人身份证号',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_package_id` (`package_id`),
    CONSTRAINT `fk_broadband_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_broadband_package` FOREIGN KEY (`package_id`) REFERENCES `package` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='宽带表';

CREATE TABLE IF NOT EXISTS `phone_number_pool` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `phone_number` VARCHAR(20) NOT NULL COMMENT '手机号码',
    `status` VARCHAR(20) NOT NULL DEFAULT 'available' COMMENT '状态：available/used',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pool_phone` (`phone_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='号池表';

SET FOREIGN_KEY_CHECKS = 1;

-- 清空数据（幂等：表已存在才执行 TRUNCATE）
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE `order`;
TRUNCATE TABLE `broadband`;
TRUNCATE TABLE `phone_card`;
TRUNCATE TABLE `phone_number_pool`;
TRUNCATE TABLE `package`;
TRUNCATE TABLE `user`;
SET FOREIGN_KEY_CHECKS = 1;

-- 初始化套餐数据
INSERT INTO `package` (`name`, `price`, `description`, `type`) VALUES
('基础套餐', 39.00, '包含100分钟通话，1GB流量', '手机套餐'),
('超值套餐', 59.00, '包含300分钟通话，10GB流量', '手机套餐'),
('无限流量套餐', 99.00, '包含500分钟通话，无限流量', '手机套餐'),
('学生特惠套餐', 19.00, '包含200分钟通话，30GB流量（限校园区域）', '手机套餐'),
('商务精英套餐', 199.00, '包含1000分钟通话，60GB流量，优先接入', '手机套餐'),
('50M宽带', 300.00, '50M光纤宽带，一年', '宽带套餐'),
('100M宽带', 500.00, '100M光纤宽带，一年', '宽带套餐'),
('200M宽带', 800.00, '200M光纤宽带，一年', '宽带套餐'),
('千兆宽带', 1200.00, '1000M光纤宽带，一年，送路由器', '宽带套餐'),
('家庭融合套餐', 129.00, '2张手机卡（共享20G流量）+ 200M宽带', '融合套餐');

-- 初始化号池数据
INSERT IGNORE INTO `phone_number_pool` (`phone_number`, `status`) VALUES
('13800100001', 'available'),
('13800100002', 'available'),
('13800100003', 'available'),
('13800100004', 'available'),
('13800100005', 'available'),
('13800100006', 'available'),
('13800100007', 'available'),
('13800100008', 'available'),
('13800100009', 'available'),
('13800100010', 'available'),
('13912345678', 'available'),
('13987654321', 'available'),
('15000000001', 'available'),
('15000000002', 'available'),
('15000000003', 'available'),
('15000000004', 'available'),
('15000000005', 'available'),
('18888888888', 'available'),
('18866666666', 'available'),
('13311112222', 'available');

-- 初始化管理员账号 (密码: admin123 -> MD5)
INSERT IGNORE INTO `user` (`username`, `password`, `phone`, `email`, `role`, `real_name`, `id_card`) VALUES
('admin', '0192023a7bbd73250516f069df18b500', '13800000000', 'admin@operator.com', 'ADMIN', '系统管理员', '110101199001011234'),
('user1', 'e10adc3949ba59abbe56e057f20f883e', '13900000001', 'user1@test.com', 'USER', '张三', '110101199010010001');

-- 初始化手机卡数据 (用户user1拥有3张卡)
-- 13800100001: 正常使用
-- 13800100002: 已注销
-- 13800100003: 正常使用
INSERT INTO `phone_card` (`user_id`, `phone_number`, `status`, `package_id`, `create_time`)
SELECT id, '13800100001', '正常', 1, DATE_SUB(NOW(), INTERVAL 30 DAY) FROM `user` WHERE username = 'user1'
AND NOT EXISTS (SELECT 1 FROM `phone_card` WHERE phone_number = '13800100001');

INSERT INTO `phone_card` (`user_id`, `phone_number`, `status`, `package_id`, `create_time`)
SELECT id, '13800100002', '已注销', 2, DATE_SUB(NOW(), INTERVAL 60 DAY) FROM `user` WHERE username = 'user1'
AND NOT EXISTS (SELECT 1 FROM `phone_card` WHERE phone_number = '13800100002');

INSERT INTO `phone_card` (`user_id`, `phone_number`, `status`, `package_id`, `create_time`)
SELECT id, '13800100003', '正常', 3, DATE_SUB(NOW(), INTERVAL 5 DAY) FROM `user` WHERE username = 'user1'
AND NOT EXISTS (SELECT 1 FROM `phone_card` WHERE phone_number = '13800100003');

-- 更新号池状态
UPDATE `phone_number_pool` SET `status` = 'used' WHERE `phone_number` IN ('13800100001', '13800100002', '13800100003')
AND `status` != 'used';

-- 初始化宽带数据
INSERT INTO `broadband` (`user_id`, `address`, `package_id`, `status`, `install_time`)
SELECT id, '北京市朝阳区科技园A座101', 6, '已安装', DATE_SUB(NOW(), INTERVAL 20 DAY) FROM `user` WHERE username = 'user1'
AND NOT EXISTS (SELECT 1 FROM `broadband` WHERE `address` = '北京市朝阳区科技园A座101' AND `user_id` = (SELECT id FROM `user` WHERE username = 'user1'));

INSERT INTO `broadband` (`user_id`, `address`, `package_id`, `status`)
SELECT id, '上海市浦东新区软件园B座202', 7, '待安装' FROM `user` WHERE username = 'user1'
AND NOT EXISTS (SELECT 1 FROM `broadband` WHERE `address` = '上海市浦东新区软件园B座202' AND `user_id` = (SELECT id FROM `user` WHERE username = 'user1'));

-- 初始化订单数据
-- 1. 开卡订单 (已通过)
INSERT INTO `order` (`user_id`, `order_type`, `phone_card_id`, `package_id`, `status`, `create_time`)
SELECT u.id, '开卡', pc.id, 1, '已通过', DATE_SUB(NOW(), INTERVAL 30 DAY)
FROM `user` u, `phone_card` pc
WHERE u.username = 'user1' AND pc.phone_number = '13800100001'
AND NOT EXISTS (
    SELECT 1 FROM `order` o
    WHERE o.user_id = u.id AND o.phone_card_id = pc.id AND o.order_type = '开卡' AND o.package_id = 1
);

-- 2. 开卡订单 (已通过 - 对应已注销的卡)
INSERT INTO `order` (`user_id`, `order_type`, `phone_card_id`, `package_id`, `status`, `create_time`)
SELECT u.id, '开卡', pc.id, 2, '已通过', DATE_SUB(NOW(), INTERVAL 60 DAY)
FROM `user` u, `phone_card` pc
WHERE u.username = 'user1' AND pc.phone_number = '13800100002'
AND NOT EXISTS (
    SELECT 1 FROM `order` o
    WHERE o.user_id = u.id AND o.phone_card_id = pc.id AND o.order_type = '开卡' AND o.package_id = 2
);

-- 3. 销卡订单 (已通过)
INSERT INTO `order` (`user_id`, `order_type`, `phone_card_id`, `status`, `create_time`)
SELECT u.id, '销卡', pc.id, '已通过', DATE_SUB(NOW(), INTERVAL 10 DAY)
FROM `user` u, `phone_card` pc
WHERE u.username = 'user1' AND pc.phone_number = '13800100002'
AND NOT EXISTS (
    SELECT 1 FROM `order` o
    WHERE o.user_id = u.id AND o.phone_card_id = pc.id AND o.order_type = '销卡'
);

-- 4. 套餐变更订单 (已通过)
INSERT INTO `order` (`user_id`, `order_type`, `phone_card_id`, `package_id`, `status`, `create_time`)
SELECT u.id, '套餐变更', pc.id, 1, '已通过', DATE_SUB(NOW(), INTERVAL 15 DAY)
FROM `user` u, `phone_card` pc
WHERE u.username = 'user1' AND pc.phone_number = '13800100001'
AND NOT EXISTS (
    SELECT 1 FROM `order` o
    WHERE o.user_id = u.id AND o.phone_card_id = pc.id AND o.order_type = '套餐变更' AND o.package_id = 1
);

-- 5. 宽带办理订单 (已通过)
INSERT INTO `order` (`user_id`, `order_type`, `package_id`, `status`, `create_time`)
SELECT id, '宽带办理', 6, '已通过', DATE_SUB(NOW(), INTERVAL 20 DAY) FROM `user` WHERE username = 'user1'
AND NOT EXISTS (
    SELECT 1 FROM `order` o
    WHERE o.user_id = (SELECT id FROM `user` WHERE username = 'user1') AND o.order_type = '宽带办理' AND o.package_id = 6
);

-- 6. 开卡订单 (待审核 - 对应卡3)
INSERT INTO `order` (`user_id`, `order_type`, `phone_card_id`, `package_id`, `status`, `create_time`)
SELECT u.id, '开卡', pc.id, 3, '待审核', DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM `user` u, `phone_card` pc
WHERE u.username = 'user1' AND pc.phone_number = '13800100003'
AND NOT EXISTS (
    SELECT 1 FROM `order` o
    WHERE o.user_id = u.id AND o.phone_card_id = pc.id AND o.order_type = '开卡' AND o.package_id = 3 AND o.status = '待审核'
);
