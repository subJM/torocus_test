-- ========================================
-- 테스트 유저 및 지갑 데이터 생성
-- ========================================
USE torocus;

-- 테스트 유저 생성 (3명)
INSERT INTO `user`(`id`, `headimgurl`, `nickname`, `sex`, `age`, `real_name`, `reg_ip`, `last_login_ip`, `last_login_time`, `status`, `source`, `phone`, `email`, `invite_code`, `is_delete`, `password`, `pay_password`, `created`, `modifyed`, `signature`, `bitstatus`, `agency_id`, `rebate_rate`, `invite_id`, `torocus_out_limits`) VALUES 
(20000001, NULL, 'TestUser1', 1, 25, 'Test User 1', '127.0.0.1', '127.0.0.1', NOW(), 1, 1, 1000000001, 'test1@example.com', 'TEST1', 0, 'NkL34JGlJYR4Oin2PzkN6A==', NULL, NOW(), NOW(), 'Test User 1', '1', NULL, NULL, NULL, 0.000000),
(20000002, NULL, 'TestUser2', 0, 30, 'Test User 2', '127.0.0.1', '127.0.0.1', NOW(), 1, 1, 1000000002, 'test2@example.com', 'TEST2', 0, 'NkL34JGlJYR4Oin2PzkN6A==', NULL, NOW(), NOW(), 'Test User 2', '1', NULL, NULL, NULL, 0.000000),
(20000003, NULL, 'TestUser3', 1, 28, 'Test User 3', '127.0.0.1', '127.0.0.1', NOW(), 1, 1, 1000000003, 'test3@example.com', 'TEST3', 0, 'NkL34JGlJYR4Oin2PzkN6A==', NULL, NOW(), NOW(), 'Test User 3', '1', NULL, NULL, NULL, 0.000000)
ON DUPLICATE KEY UPDATE `phone`=VALUES(`phone`);

-- 테스트 유저 지갑 생성 (주소는 나중에 마이그레이션으로 생성됨)
-- user_wallet 테이블은 uid만 설정하면 자동으로 생성되므로, 여기서는 기본값으로 생성
INSERT INTO `user_wallet`(`uid`, `balance`, `frozen_amount`, `created`, `modified`, `version`) VALUES 
(20000001, 0.000000000000000000, 0.000000000000000000, NOW(), NOW(), 1),
(20000002, 0.000000000000000000, 0.000000000000000000, NOW(), NOW(), 1),
(20000003, 0.000000000000000000, 0.000000000000000000, NOW(), NOW(), 1)
ON DUPLICATE KEY UPDATE `modified`=NOW();

SELECT '✅ 테스트 유저 및 지갑 데이터 생성 완료!' AS message;
SELECT COUNT(*) as total_users FROM user WHERE id >= 20000001;
SELECT COUNT(*) as total_wallets FROM user_wallet WHERE uid >= 20000001;

