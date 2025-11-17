-- 添加关注表
-- 支持关注作者和关注文章

CREATE TABLE IF NOT EXISTS `follow` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `follower_id` BIGINT UNSIGNED NOT NULL COMMENT '关注者 ID（当前用户）',
  `following_type` VARCHAR(32) NOT NULL COMMENT '关注类型：USER（作者）或 POST（文章）',
  `following_id` BIGINT UNSIGNED NOT NULL COMMENT '被关注的对象 ID（作者ID或文章ID）',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_follow_unique` (`follower_id`, `following_type`, `following_id`),
  KEY `idx_follow_follower` (`follower_id`),
  KEY `idx_follow_following` (`following_type`, `following_id`),
  CONSTRAINT `fk_follow_follower` FOREIGN KEY (`follower_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '关注表';



