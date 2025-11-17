-- 为post表添加views字段
-- 如果表已经存在，执行此脚本添加字段
-- 注意：如果字段已存在会报错，可以忽略

ALTER TABLE `post`
ADD COLUMN `views` INT NOT NULL DEFAULT 0 COMMENT '浏览次数' AFTER `reading_time`;



