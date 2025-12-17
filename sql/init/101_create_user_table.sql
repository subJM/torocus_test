-- ========================================
-- user 테이블 생성 및 초기 데이터 삽입
-- ========================================
USE torocus;

-- user 테이블 생성
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `headimgurl` VARCHAR(255) DEFAULT NULL,
  `nickname` VARCHAR(100) DEFAULT NULL,
  `sex` INT DEFAULT NULL,
  `age` INT DEFAULT NULL,
  `real_name` VARCHAR(100) DEFAULT NULL,
  `reg_ip` VARCHAR(45) DEFAULT NULL,
  `last_login_ip` VARCHAR(45) DEFAULT NULL,
  `last_login_time` DATETIME DEFAULT NULL,
  `status` INT DEFAULT 1,
  `source` INT DEFAULT 1,
  `phone` BIGINT DEFAULT NULL,
  `email` VARCHAR(100) DEFAULT NULL,
  `invite_code` VARCHAR(10) DEFAULT NULL,
  `is_delete` INT DEFAULT 0,
  `password` VARCHAR(255) DEFAULT NULL,
  `pay_password` VARCHAR(255) DEFAULT NULL,
  `created` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `modifyed` DATETIME DEFAULT NULL,
  `signature` TEXT DEFAULT NULL,
  `bitstatus` VARCHAR(10) DEFAULT '1',
  `agency_id` BIGINT DEFAULT NULL,
  `rebate_rate` DECIMAL(10,2) DEFAULT NULL,
  `invite_id` BIGINT DEFAULT NULL,
  `torocus_out_limits` DECIMAL(18,8) DEFAULT 0,
  INDEX `idx_phone` (`phone`),
  INDEX `idx_status` (`status`),
  INDEX `idx_created` (`created`),
  INDEX `idx_agency_id` (`agency_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='사용자 테이블';

-- 초기 샘플 데이터 삽입 (테스트용)
INSERT INTO `user`(`id`, `headimgurl`, `nickname`, `sex`, `age`, `real_name`, `reg_ip`, `last_login_ip`, `last_login_time`, `status`, `source`, `phone`, `email`, `invite_code`, `is_delete`, `password`, `pay_password`, `created`, `modifyed`, `signature`, `bitstatus`, `agency_id`, `rebate_rate`, `invite_id`, `torocus_out_limits`) VALUES 
(10001695, NULL, '3858', 0, NULL, NULL, '218.148.230.253', '39.7.24.252', '2024-08-08 11:20:05', 1, 1, 1074523858, NULL, 'kUoT', 0, 'NkL34JGlJYR4Oin2PzkN6A==', NULL, '2024-08-05 22:57:14', '2024-08-08 11:20:05', NULL, '1', NULL, NULL, NULL, 0.000000),
(10001696, NULL, '4123', NULL, NULL, NULL, '218.148.230.253', '0', NULL, 1, 1, 101234123, NULL, 'MtML', 0, 'NkL34JGlJYR4Oin2PzkN6A==', NULL, '2024-08-06 23:20:06', NULL, NULL, '1', NULL, NULL, NULL, 0.000000),
(10001697, NULL, '2912', NULL, NULL, NULL, '118.235.65.254', '0', NULL, 1, 1, 104552912, NULL, 'KMJt', 0, 'sj8TylmOJon19Ks5ef4mgw==', NULL, '2024-08-06 23:20:32', '2024-08-08 20:28:36', NULL, '1', NULL, NULL, NULL, 0.000000),
(10001698, NULL, '2334', NULL, NULL, NULL, '218.148.230.253', '218.148.230.253', '2024-08-08 10:05:14', 1, 1, 101122334, NULL, 'djmP', 0, 'NkL34JGlJYR4Oin2PzkN6A==', NULL, '2024-08-06 23:21:46', '2024-08-08 10:05:14', NULL, '1', NULL, NULL, NULL, 0.000000),
(10001699, NULL, '2912', NULL, NULL, NULL, '118.235.65.254', '118.235.65.254', '2024-08-06 23:23:02', 1, 1, 1084552912, NULL, 'URMs', 0, 'sj8TylmOJon19Ks5ef4mgw==', NULL, '2024-08-06 23:22:58', '2024-08-06 23:23:02', NULL, '1', NULL, NULL, NULL, 0.000000),
(10001700, '/headimg/20240807/147e8f6d400f4d759ec2c5c322f98203.jpg', '뚜벅이', 1, 19, NULL, '39.7.51.132', '110.70.55.157', '2024-08-23 13:08:40', 1, 1, 1046820078, NULL, 'kfRF', 0, '2yMZ9nyC/tmeIGw1Nbu6Qw==', NULL, '2024-08-06 23:38:12', '2024-08-23 13:08:40', 'ㅋㅋㅋㅋ', '1', NULL, NULL, NULL, 0.000000),
(10001701, NULL, '2275', NULL, NULL, NULL, '14.32.60.189', '106.101.68.46', '2024-08-29 12:27:58', 1, 1, 1044882275, NULL, 'sJrB', 0, 'jNqLbzWbgOC1TqC3GKZXFQ==', NULL, '2024-08-07 18:05:33', '2024-08-29 12:27:58', NULL, '1', NULL, NULL, NULL, 0.000000),
(10001702, NULL, '3944', NULL, NULL, NULL, '124.62.152.6', '124.62.152.6', '2024-08-20 00:36:41', 1, 1, 1037003944, NULL, 'VMwo', 0, 'XeJaHKcUM4KRQtkktroe7w==', NULL, '2024-08-09 19:17:14', '2024-08-20 00:36:41', NULL, '1', NULL, NULL, NULL, 0.000000)
ON DUPLICATE KEY UPDATE `phone`=VALUES(`phone`);

SELECT '✅ user 테이블 생성 및 초기 데이터 삽입 완료!' AS message;





