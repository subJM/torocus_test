-- 기존 유저들의 Hot Wallet 공유 주소를 개별 주소로 마이그레이션
-- 주의: 이 스크립트는 백엔드 서비스를 통해 실행하는 것을 권장합니다.
-- 직접 실행 시 주의가 필요합니다.

USE torocus;

-- 1. 기존 유저들의 주소 확인 (Hot Wallet 주소를 공유하고 있는 경우)
-- UserWallet 테이블에서 주소가 있지만 DepositAddressMapping에 없는 경우를 찾음

-- 2. 마이그레이션 전 확인 쿼리
SELECT 
    uw.uid,
    uw.bit_trx_addr,
    uw.bit_bnb_addr,
    uw.bit_torocus_trc20_addr,
    uw.bit_cnm_addr,
    COUNT(dam.id) as mapping_count
FROM user_wallet uw
LEFT JOIN deposit_address_mapping dam ON dam.user_id = uw.uid
WHERE uw.uid IS NOT NULL
GROUP BY uw.uid, uw.bit_trx_addr, uw.bit_bnb_addr, uw.bit_torocus_trc20_addr, uw.bit_cnm_addr
HAVING mapping_count = 0
LIMIT 10;

-- 3. 마이그레이션은 백엔드 서비스를 통해 실행
-- AddressGeneratorService.migrateExistingUserAddresses() 메서드 사용 권장
-- 이유: 
--   - 주소 생성은 AddressGenerator.generateAddress()를 사용해야 함
--   - 중복 주소 방지를 위한 트랜잭션 처리 필요
--   - 에러 처리 및 로깅 필요

-- 4. 마이그레이션 후 확인 쿼리
SELECT 
    dam.user_id,
    dam.coin_type,
    dam.external_address,
    dam.created
FROM deposit_address_mapping dam
WHERE dam.user_id IN (
    SELECT DISTINCT uid FROM user_wallet WHERE uid IS NOT NULL
)
ORDER BY dam.user_id, dam.coin_type;

