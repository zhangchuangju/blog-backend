-- 为用户表添加个人简介字段
-- 如果表已经存在，执行此脚本添加字段
-- 注意：如果字段已存在会报错，可以忽略

ALTER TABLE `user`
ADD COLUMN `bio` VARCHAR(500) DEFAULT NULL COMMENT '个人简介' AFTER `avatar`;



