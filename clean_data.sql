-- 清理不完整数据脚本

-- 1. 清理用户表 (User)
-- 删除用户名、密码或手机号为空的记录
DELETE FROM `user` WHERE `username` IS NULL OR `username` = '' OR `password` IS NULL OR `password` = '' OR `phone` IS NULL OR `phone` = '';
-- 删除角色为USER但没有实名认证（无真实姓名或身份证）的记录
DELETE FROM `user` WHERE `role` = 'USER' AND (`real_name` IS NULL OR `real_name` = '' OR `id_card` IS NULL OR `id_card` = '');

-- 2. 清理手机卡表 (PhoneCard)
-- 删除关联用户ID为空或手机号为空的记录
DELETE FROM `phone_card` WHERE `user_id` IS NULL OR `phone_number` IS NULL OR `phone_number` = '';
-- 删除孤儿数据：关联的用户ID在用户表中不存在
DELETE FROM `phone_card` WHERE `user_id` NOT IN (SELECT `id` FROM `user`);

-- 3. 清理宽带表 (Broadband)
-- 删除关联用户ID为空、地址为空或套餐ID为空的记录
DELETE FROM `broadband` WHERE `user_id` IS NULL OR `address` IS NULL OR `address` = '' OR `package_id` IS NULL;
-- 删除孤儿数据：关联的用户ID在用户表中不存在
DELETE FROM `broadband` WHERE `user_id` NOT IN (SELECT `id` FROM `user`);

-- 4. 清理订单表 (Order)
-- 删除关联用户ID为空或订单类型为空的记录
DELETE FROM `order` WHERE `user_id` IS NULL OR `order_type` IS NULL OR `order_type` = '';
-- 删除孤儿数据：关联的用户ID在用户表中不存在
DELETE FROM `order` WHERE `user_id` NOT IN (SELECT `id` FROM `user`);

-- 5. 清理号码池表 (PhoneNumberPool)
-- 删除号码为空的记录
DELETE FROM `phone_number_pool` WHERE `phone_number` IS NULL OR `phone_number` = '';

-- 6. 清理套餐表 (Package)
-- 删除套餐名称或价格为空的记录
DELETE FROM `package` WHERE `name` IS NULL OR `name` = '' OR `price` IS NULL;

SELECT 'Data cleanup completed successfully.' AS result;
