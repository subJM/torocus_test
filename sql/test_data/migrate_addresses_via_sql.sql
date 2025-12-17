-- ========================================
-- 주소 마이그레이션을 위한 SQL 스크립트
-- 주의: 실제 주소 생성은 Java 서비스를 통해 실행해야 합니다.
-- 이 스크립트는 마이그레이션 전 상태를 확인하는 용도입니다.
-- ========================================
USE torocus;

-- 마이그레이션 대상 유저 확인
SELECT 
    u.id as user_id,
    u.nickname,
    u.phone,
    COUNT(DISTINCT dam.coin_type) as existing_address_count,
    GROUP_CONCAT(DISTINCT dam.coin_type) as existing_coins
FROM user u
LEFT JOIN user_wallet uw ON u.id = uw.uid
LEFT JOIN deposit_address_mapping dam ON u.id = dam.user_id AND dam.coin_type IN ('USDT_TRC20', 'TRX', 'CNM', 'BNB')
WHERE u.id >= 20000001
GROUP BY u.id, u.nickname, u.phone
ORDER BY u.id;

-- 주소가 없는 유저 확인
SELECT 
    u.id as user_id,
    u.nickname,
    COUNT(DISTINCT dam.coin_type) as address_count
FROM user u
LEFT JOIN deposit_address_mapping dam ON u.id = dam.user_id AND dam.coin_type IN ('USDT_TRC20', 'TRX', 'CNM', 'BNB')
WHERE u.id >= 20000001
GROUP BY u.id, u.nickname
HAVING address_count < 4
ORDER BY u.id;

SELECT '✅ 마이그레이션 대상 확인 완료! Java 서비스를 통해 주소를 생성하세요.' AS message;

