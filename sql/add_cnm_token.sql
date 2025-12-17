-- ============================================
-- CNM 토큰 (BSC BEP-20) 추가 SQL 스크립트
-- 컨트랙트 주소: 0xD350Ad851fEfAd9c4Ef0c3697a594507cEf32252
-- ============================================

-- 1. user_wallet 테이블에 CNM 필드 추가
-- MySQL 8.0 호환: IF NOT EXISTS 대신 컬럼 존재 여부 확인 후 추가
SET @dbname = DATABASE();
SET @tablename = 'user_wallet';
SET @columnname1 = 'bit_cnm';
SET @columnname2 = 'bit_cnm_addr';

-- bit_cnm 필드 추가
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (TABLE_SCHEMA = @dbname)
      AND (TABLE_NAME = @tablename)
      AND (COLUMN_NAME = @columnname1)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN `', @columnname1, '` DECIMAL(20, 8) DEFAULT 0.00000000 COMMENT ''CNM 잔액'';')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- bit_cnm_addr 필드 추가
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (TABLE_SCHEMA = @dbname)
      AND (TABLE_NAME = @tablename)
      AND (COLUMN_NAME = @columnname2)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN `', @columnname2, '` VARCHAR(100) DEFAULT NULL COMMENT ''CNM 입금 주소'';')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- 인덱스 추가 (성능 최적화)
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
    WHERE
      (TABLE_SCHEMA = @dbname)
      AND (TABLE_NAME = @tablename)
      AND (INDEX_NAME = 'idx_bit_cnm_addr')
  ) > 0,
  'SELECT 1',
  CONCAT('CREATE INDEX `idx_bit_cnm_addr` ON `', @tablename, '`(`', @columnname2, '`);')
));
PREPARE createIndexIfNotExists FROM @preparedStatement;
EXECUTE createIndexIfNotExists;
DEALLOCATE PREPARE createIndexIfNotExists;

-- 2. fee_config 테이블에 CNM 수수료 설정 추가 (테이블이 존재하는 경우에만)
SET @table_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES 
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'fee_config');

SET @sql_fee = CONCAT('INSERT INTO `fee_config` (',
  '`coin_type`, `fee_type`, `fixed_fee`, `rate_fee`, `min_fee`, `max_fee`, ',
  '`gas_refill_amount`, `gas_min_threshold`, `min_withdraw_amount`, `enabled`, `created`, `modified`',
  ') VALUES (',
  '''CNM'', ''rate'', 0.0, 0.001, 0.0, 1000.0, 0.05, 0.005, 10.0, 1, NOW(), NOW()',
  ') ON DUPLICATE KEY UPDATE ',
  '`fee_type` = ''rate'', `rate_fee` = 0.001, `gas_refill_amount` = 0.05, ',
  '`gas_min_threshold` = 0.005, `min_withdraw_amount` = 10.0, `enabled` = 1, `modified` = NOW();'
);

SET @preparedStatement = IF(@table_exists > 0, @sql_fee, 'SELECT 1');
PREPARE insertFeeConfig FROM @preparedStatement;
EXECUTE insertFeeConfig;
DEALLOCATE PREPARE insertFeeConfig;

-- 3. sys_symbol_contract 테이블에 CNM 컨트랙트 정보 추가 (테이블이 존재하는 경우에만)
SET @table_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES 
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_symbol_contract');

SET @sql_symbol = CONCAT('INSERT INTO `sys_symbol_contract` (',
  '`symbol`, `chain_type`, `contract_address`, `decimals`, `enabled`, `created`, `modified`',
  ') VALUES (',
  '''CNM'', ''BSC'', ''0xD350Ad851fEfAd9c4Ef0c3697a594507cEf32252'', 18, 1, NOW(), NOW()',
  ') ON DUPLICATE KEY UPDATE ',
  '`contract_address` = ''0xD350Ad851fEfAd9c4Ef0c3697a594507cEf32252'', ',
  '`decimals` = 18, `enabled` = 1, `modified` = NOW();'
);

SET @preparedStatement = IF(@table_exists > 0, @sql_symbol, 'SELECT 1');
PREPARE insertSymbolContract FROM @preparedStatement;
EXECUTE insertSymbolContract;
DEALLOCATE PREPARE insertSymbolContract;

-- 4. 기존 사용자 지갑에 CNM 필드 초기화 (선택사항)
-- UPDATE `user_wallet` SET 
--     `bit_cnm` = 0.00000000,
--     `bit_cnm_addr` = NULL
-- WHERE `bit_cnm` IS NULL;
