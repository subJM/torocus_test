-- ========================================
-- user_wallet 테이블에 TRX 컬럼 추가
-- ========================================
USE torocus;

-- bit_trx 컬럼 추가
SET @dbname = DATABASE();
SET @tablename = 'user_wallet';
SET @columnname = 'bit_trx';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' DECIMAL(36,18) DEFAULT 0.000000000000000000 COMMENT ''TRX 잔액'' AFTER bit_usdt_erc20_addr;')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- bit_trx_addr 컬럼 추가
SET @columnname = 'bit_trx_addr';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' VARCHAR(128) DEFAULT NULL COMMENT ''TRX 지갑 주소'' AFTER bit_trx;')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

SELECT '✅ user_wallet 테이블에 TRX 컬럼 추가 완료!' AS message;





