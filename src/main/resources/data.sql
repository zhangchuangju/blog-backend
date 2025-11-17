INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `email`, `role`, `status`, `created_at`, `updated_at`)
VALUES (
  1,
  'admin',
  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
  '管理员',
  'admin@example.com',
  'ADMIN',
  1,
  NOW(),
  NOW()
)
ON DUPLICATE KEY UPDATE `username` = VALUES(`username`);




