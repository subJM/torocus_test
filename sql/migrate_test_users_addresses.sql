-- ========================================
-- 테스트 유저 주소 마이그레이션 (수동 실행용)
-- 실제로는 백엔드 서비스를 통해 실행해야 합니다.
-- 이 스크립트는 참고용입니다.
-- ========================================
USE torocus;

-- 현재 상태 확인
SELECT '=== 마이그레이션 전 상태 ===' AS message;
SELECT 
    uw.uid,
    u.nickname,
    COUNT(DISTINCT dam.coin_type) as existing_addresses
FROM user_wallet uw
LEFT JOIN user u ON uw.uid = u.id
LEFT JOIN deposit_address_mapping dam ON uw.uid = dam.user_id AND dam.coin_type IN ('USDT_TRC20', 'TRX', 'CNM', 'BNB')
WHERE u.phone IN (13800138001, 13800138002, 13800138003)
GROUP BY uw.uid, u.nickname;

-- 참고: 실제 주소 생성은 백엔드 서비스(AddressGeneratorService)를 통해 실행해야 합니다.
-- 이유: 주소 생성 시 암호화 및 검증 로직이 필요하기 때문입니다.

