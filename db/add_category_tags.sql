-- 为已存在的post表添加category和tags字段
-- 如果表已经存在，执行此脚本添加字段
-- 注意：如果字段已存在会报错，可以忽略

ALTER TABLE `post` 
ADD COLUMN `category` VARCHAR(100) DEFAULT NULL COMMENT '分类' AFTER `content`;

ALTER TABLE `post` 
ADD COLUMN `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签（逗号分隔）' AFTER `category`;

