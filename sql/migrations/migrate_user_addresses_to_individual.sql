-- ========================================
-- 기존 유저들의 Hot Wallet 공유 주소를 개별 주소로 마이그레이션
-- ========================================
USE torocus;

-- 주의: 이 스크립트는 백엔드 서비스를 통해 실행하는 것을 권장합니다.
-- 직접 SQL로 실행 시 주의가 필요합니다.

-- 1. 기존 유저 중 DepositAddressMapping에 주소가 없는 경우 확인
--    (이미 개별 주소가 있는 유저는 제외)

-- 2. 마이그레이션 대상 유저 확인 쿼리
-- SELECT DISTINCT uw.uid
-- FROM user_wallet uw
-- WHERE uw.uid IS NOT NULL
--   AND uw.uid NOT IN (
--     SELECT DISTINCT dam.user_id
--     FROM deposit_address_mapping dam
--     WHERE dam.coin_type IN ('USDT_TRC20', 'TRX', 'CNM', 'BNB')
--   );

-- 3. 마이그레이션은 백엔드 서비스를 통해 실행:
--    - AddressGeneratorService.generateAllAddresses(uid) 호출
--    - 각 유저별로 4개 코인 주소 생성
--    - DepositAddressMapping에 저장
--    - UserWallet 테이블에도 주소 업데이트

-- 4. 마이그레이션 후 검증 쿼리
-- SELECT 
--   uw.uid,
--   COUNT(DISTINCT dam.coin_type) as coin_count
-- FROM user_wallet uw
-- LEFT JOIN deposit_address_mapping dam ON uw.uid = dam.user_id
-- WHERE dam.coin_type IN ('USDT_TRC20', 'TRX', 'CNM', 'BNB')
-- GROUP BY uw.uid
-- HAVING coin_count < 4;

-- 참고: 실제 마이그레이션은 Java 서비스로 구현하여 실행하는 것을 권장합니다.
-- 이유: 주소 생성 시 암호화 및 검증 로직이 필요하기 때문입니다.

