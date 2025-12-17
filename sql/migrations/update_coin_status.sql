-- 코인 활성화 관리
-- 4개 코인만 활성화: USDT_TRC20, TRX, CNM, BNB
-- 기타 코인은 비활성화 처리

USE torocus;

-- fee_config 테이블이 있다면 코인 활성화 상태 업데이트
-- 4개 코인만 활성화
UPDATE `fee_config` SET `enabled` = 1 
WHERE `coin_type` IN ('USDT_TRC20', 'TRX', 'CNM', 'BNB');

-- 기타 코인 비활성화
UPDATE `fee_config` SET `enabled` = 0 
WHERE `coin_type` NOT IN ('USDT_TRC20', 'TRX', 'CNM', 'BNB');

-- hot_wallet 테이블이 있다면 코인 상태 업데이트
-- 4개 코인만 활성화
UPDATE `hot_wallet` SET `status` = 1 
WHERE `coin_type` IN ('USDT_TRC20', 'TRX', 'CNM', 'BNB');

-- 기타 코인 비활성화
UPDATE `hot_wallet` SET `status` = 0 
WHERE `coin_type` NOT IN ('USDT_TRC20', 'TRX', 'CNM', 'BNB');

-- 확인 쿼리
SELECT `coin_type`, `enabled` FROM `fee_config` WHERE `enabled` = 1;
SELECT `coin_type`, `status` FROM `hot_wallet` WHERE `status` = 1;

