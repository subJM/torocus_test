-- ========================================
-- 테스트 유저 데이터 추가
-- ========================================
USE torocus;

-- 테스트 유저 3명 추가
INSERT INTO `user` (nickname, status, source, phone, is_delete, password, created, bitstatus)
VALUES 
    ('TestUser1', 1, 1, 13800138001, 0, 'NkL34JGlJYR4Oin2PzkN6A==', NOW(), '1'),
    ('TestUser2', 1, 1, 13800138002, 0, 'NkL34JGlJYR4Oin2PzkN6A==', NOW(), '1'),
    ('TestUser3', 1, 1, 13800138003, 0, 'NkL34JGlJYR4Oin2PzkN6A==', NOW(), '1')
ON DUPLICATE KEY UPDATE phone=VALUES(phone);

-- 각 유저의 지갑 생성 (user_wallet)
INSERT INTO `user_wallet` (uid, balance, frozen_amount, created, modified, version)
SELECT id, 0.000000000000000000, 0.000000000000000000, NOW(), NOW(), 1
FROM `user`
WHERE phone IN (13800138001, 13800138002, 13800138003)
  AND id NOT IN (SELECT uid FROM user_wallet WHERE uid IS NOT NULL)
ON DUPLICATE KEY UPDATE uid=VALUES(uid);

-- 확인 쿼리
SELECT '=== 테스트 유저 추가 완료 ===' AS message;
SELECT id, nickname, phone, status, created FROM `user` WHERE phone IN (13800138001, 13800138002, 13800138003);
SELECT '=== 유저 지갑 확인 ===' AS message;
SELECT uw.id, uw.uid, u.nickname, uw.balance, uw.created 
FROM user_wallet uw
LEFT JOIN user u ON uw.uid = u.id
WHERE u.phone IN (13800138001, 13800138002, 13800138003);

