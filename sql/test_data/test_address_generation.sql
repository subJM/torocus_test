-- ========================================
-- 주소 생성 테스트를 위한 간단한 확인 스크립트
-- 실제 주소 생성은 Java 서비스를 통해 실행됩니다.
-- ========================================
USE torocus;

-- 테스트 유저 확인
SELECT '=== 테스트 유저 목록 ===' AS info;
SELECT id, nickname, phone, created FROM user WHERE id >= 20000001 ORDER BY id;

-- 테스트 유저 지갑 확인
SELECT '=== 테스트 유저 지갑 목록 ===' AS info;
SELECT id, uid, created FROM user_wallet WHERE uid >= 20000001 ORDER BY uid;

-- 현재 주소 매핑 상태 확인
SELECT '=== 현재 주소 매핑 상태 ===' AS info;
SELECT 
    dam.user_id,
    u.nickname,
    dam.coin_type,
    dam.external_address,
    dam.created
FROM deposit_address_mapping dam
JOIN user u ON dam.user_id = u.id
WHERE dam.user_id >= 20000001
ORDER BY dam.user_id, dam.coin_type;

-- 주소가 없는 유저 확인
SELECT '=== 주소가 없는 유저 (마이그레이션 필요) ===' AS info;
SELECT 
    u.id,
    u.nickname,
    COUNT(DISTINCT dam.coin_type) as address_count,
    CASE 
        WHEN COUNT(DISTINCT dam.coin_type) = 0 THEN '주소 없음 - 마이그레이션 필요'
        WHEN COUNT(DISTINCT dam.coin_type) < 4 THEN CONCAT('일부 주소만 있음 (', COUNT(DISTINCT dam.coin_type), '/4)')
        ELSE '모든 주소 있음'
    END as status
FROM user u
LEFT JOIN deposit_address_mapping dam ON u.id = dam.user_id AND dam.coin_type IN ('USDT_TRC20', 'TRX', 'CNM', 'BNB')
WHERE u.id >= 20000001
GROUP BY u.id, u.nickname
ORDER BY u.id;

SELECT '✅ 확인 완료! Java 서비스를 통해 주소를 생성하세요.' AS message;

