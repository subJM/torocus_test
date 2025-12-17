-- ========================================
-- BIC BANG 메인넷 통합 데이터베이스 스키마
-- 6개 코인 (USDT_TRC20, TRX, ETH, BTC, BNB, SOL)
-- ========================================
USE torocus;

-- 1. fee_config 테이블 생성
CREATE TABLE IF NOT EXISTS `fee_config` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `coin_type` VARCHAR(20) NOT NULL UNIQUE COMMENT '코인 타입 (예: USDT_TRC20, TRX, ETH, BTC, BNB, SOL)',
  `fee_type` ENUM('fixed', 'rate', 'hybrid') DEFAULT 'hybrid' COMMENT '수수료 타입: fixed(고정), rate(비율), hybrid(혼합)',
  `fixed_fee` DECIMAL(18,8) DEFAULT 0.00000000 COMMENT '고정 수수료',
  `rate_fee` DECIMAL(10,6) DEFAULT 0.000000 COMMENT '비율 수수료 (예: 0.005 = 0.5%)',
  `min_fee` DECIMAL(18,8) DEFAULT 0.00000000 COMMENT '최소 수수료',
  `max_fee` DECIMAL(18,8) DEFAULT 0.00000000 COMMENT '최대 수수료',
  `gas_refill_amount` DECIMAL(18,8) DEFAULT 0.00000000 COMMENT '가스비 자동 충전 금액',
  `gas_min_threshold` DECIMAL(18,8) DEFAULT 0.00000000 COMMENT '가스비 최소 임계값 (이하 시 자동 충전)',
  `enabled` TINYINT DEFAULT 1 COMMENT '활성화 여부 (1: 활성, 0: 비활성)',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_coin_type` (`coin_type`),
  INDEX `idx_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='코인별 수수료 설정';

-- 2. withdrawal_limit 테이블 생성
CREATE TABLE IF NOT EXISTS `withdrawal_limit` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '사용자 ID',
  `coin_type` VARCHAR(20) NOT NULL COMMENT '코인 타입',
  `daily_limit` DECIMAL(18,8) DEFAULT 50000.00000000 COMMENT '일일 출금 한도',
  `daily_used` DECIMAL(18,8) DEFAULT 0.00000000 COMMENT '일일 사용 금액',
  `monthly_limit` DECIMAL(18,8) DEFAULT 500000.00000000 COMMENT '월간 출금 한도',
  `monthly_used` DECIMAL(18,8) DEFAULT 0.00000000 COMMENT '월간 사용 금액',
  `last_reset_date` DATE COMMENT '마지막 리셋 날짜',
  `kyc_level` TINYINT DEFAULT 1 COMMENT 'KYC 레벨 (1: 기본, 2: 중급, 3: 고급)',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY `uk_user_coin` (`user_id`, `coin_type`),
  INDEX `idx_last_reset` (`last_reset_date`),
  INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='사용자별 출금 한도';

-- 3. withdrawal_transaction 테이블 생성
CREATE TABLE IF NOT EXISTS `withdrawal_transaction` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '사용자 ID',
  `coin_type` VARCHAR(20) NOT NULL COMMENT '코인 타입',
  `amount` DECIMAL(18,8) NOT NULL COMMENT '출금 금액',
  `fee` DECIMAL(18,8) DEFAULT 0.00000000 COMMENT '수수료',
  `net_amount` DECIMAL(18,8) NOT NULL COMMENT '실제 수령 금액 (amount - fee)',
  `from_address` VARCHAR(128) COMMENT '출금 주소 (플랫폼 Hot Wallet)',
  `to_address` VARCHAR(128) NOT NULL COMMENT '입금 주소 (사용자 외부 지갑)',
  `tx_hash` VARCHAR(128) COMMENT '블록체인 트랜잭션 해시',
  `status` ENUM('pending', 'processing', 'confirming', 'confirmed', 'failed') DEFAULT 'pending' COMMENT '상태',
  `confirmations` INT DEFAULT 0 COMMENT '현재 컨펌 수',
  `required_confirmations` INT DEFAULT 12 COMMENT '필요한 컨펌 수 (BTC: 6, ETH: 12, TRX: 19)',
  `error_message` TEXT COMMENT '실패 사유',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '출금 요청 시각',
  `confirmed_at` DATETIME COMMENT '최종 컨펌 완료 시각',
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_status` (`status`),
  INDEX `idx_tx_hash` (`tx_hash`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='출금 트랜잭션 이력';

-- 4. gas_refill_log 테이블 생성
CREATE TABLE IF NOT EXISTS `gas_refill_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '사용자 ID',
  `coin_type` VARCHAR(20) NOT NULL COMMENT '가스비 코인 타입 (TRX, ETH, BNB, SOL)',
  `amount` DECIMAL(18,8) NOT NULL COMMENT '충전 금액',
  `from_address` VARCHAR(128) COMMENT '마스터 가스 지갑 주소',
  `to_address` VARCHAR(128) NOT NULL COMMENT '사용자 지갑 주소',
  `tx_hash` VARCHAR(128) COMMENT '트랜잭션 해시',
  `status` ENUM('SUCCESS', 'FAILED') DEFAULT 'SUCCESS' COMMENT '충전 상태',
  `message` TEXT COMMENT '로그 메시지',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_coin_type` (`coin_type`),
  INDEX `idx_status` (`status`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='가스비 자동 충전 로그';

-- ========================================
-- 초기 데이터 INSERT
-- ========================================

-- fee_config 초기 데이터 (6개 코인)
INSERT INTO `fee_config` (`coin_type`, `fee_type`, `fixed_fee`, `rate_fee`, `min_fee`, `max_fee`, `gas_refill_amount`, `gas_min_threshold`, `enabled`) VALUES
('USDT_TRC20', 'hybrid', 1.00000000, 0.005000, 1.00000000, 10.00000000, 0.00000000, 0.00000000, 1),
('TRX', 'hybrid', 0.50000000, 0.003000, 0.50000000, 5.00000000, 15.00000000, 10.00000000, 1),
('ETH', 'hybrid', 0.00100000, 0.005000, 0.00500000, 0.05000000, 0.01000000, 0.00500000, 1),
('BTC', 'hybrid', 0.00010000, 0.003000, 0.00050000, 0.00500000, 0.00000000, 0.00000000, 1),
('BNB', 'hybrid', 0.00500000, 0.004000, 0.01000000, 0.10000000, 0.00500000, 0.00300000, 1),
('SOL', 'hybrid', 0.01000000, 0.004000, 0.02000000, 0.20000000, 0.01000000, 0.00500000, 1)
ON DUPLICATE KEY UPDATE
  `fee_type` = VALUES(`fee_type`),
  `fixed_fee` = VALUES(`fixed_fee`),
  `rate_fee` = VALUES(`rate_fee`),
  `min_fee` = VALUES(`min_fee`),
  `max_fee` = VALUES(`max_fee`),
  `gas_refill_amount` = VALUES(`gas_refill_amount`),
  `gas_min_threshold` = VALUES(`gas_min_threshold`),
  `enabled` = VALUES(`enabled`),
  `updated_at` = CURRENT_TIMESTAMP;

-- ========================================
-- user_wallet 테이블 확장 (BNB, SOL 컬럼 추가)
-- ========================================

-- BNB 컬럼 추가 (이미 존재하면 무시)
SET @dbname = DATABASE();
SET @tablename = 'user_wallet';
SET @columnname = 'bit_bnb';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' DECIMAL(18,8) DEFAULT 0.00000000 COMMENT ''BNB 잔액'' AFTER bit_torocus_erc20_addr;')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

SET @columnname = 'bit_bnb_addr';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' VARCHAR(128) DEFAULT '''' COMMENT ''BNB 지갑 주소'' AFTER bit_bnb;')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- SOL 컬럼 추가 (이미 존재하면 무시)
SET @columnname = 'bit_sol';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' DECIMAL(18,8) DEFAULT 0.00000000 COMMENT ''SOL 잔액'' AFTER bit_bnb_addr;')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

SET @columnname = 'bit_sol_addr';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' VARCHAR(128) DEFAULT '''' COMMENT ''SOL 지갑 주소'' AFTER bit_sol;')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- ========================================
-- sys_user 테이블 확장 (2FA 지원)
-- ========================================

-- 2FA secret 컬럼 추가
SET @tablename = 'sys_user';
SET @columnname = 'two_factor_secret';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' VARCHAR(32) DEFAULT NULL COMMENT ''2FA TOTP Secret Key'' AFTER password;')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

SET @columnname = 'two_factor_enabled';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE
      (table_name = @tablename)
      AND (table_schema = @dbname)
      AND (column_name = @columnname)
  ) > 0,
  'SELECT 1',
  CONCAT('ALTER TABLE ', @tablename, ' ADD COLUMN ', @columnname, ' TINYINT DEFAULT 0 COMMENT ''2FA 활성화 여부 (0: 비활성, 1: 활성)'' AFTER two_factor_secret;')
));
PREPARE alterIfNotExists FROM @preparedStatement;
EXECUTE alterIfNotExists;
DEALLOCATE PREPARE alterIfNotExists;

-- ========================================
-- 인덱스 최적화
-- ========================================

-- withdrawal_transaction 복합 인덱스
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
    WHERE
      (table_name = 'withdrawal_transaction')
      AND (table_schema = @dbname)
      AND (index_name = 'idx_user_status')
  ) > 0,
  'SELECT 1',
  'CREATE INDEX idx_user_status ON withdrawal_transaction (user_id, status);'
));
PREPARE createIndexIfNotExists FROM @preparedStatement;
EXECUTE createIndexIfNotExists;
DEALLOCATE PREPARE createIndexIfNotExists;

SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
    WHERE
      (table_name = 'withdrawal_transaction')
      AND (table_schema = @dbname)
      AND (index_name = 'idx_coin_status')
  ) > 0,
  'SELECT 1',
  'CREATE INDEX idx_coin_status ON withdrawal_transaction (coin_type, status);'
));
PREPARE createIndexIfNotExists FROM @preparedStatement;
EXECUTE createIndexIfNotExists;
DEALLOCATE PREPARE createIndexIfNotExists;

-- gas_refill_log 복합 인덱스
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
    WHERE
      (table_name = 'gas_refill_log')
      AND (table_schema = @dbname)
      AND (index_name = 'idx_user_coin')
  ) > 0,
  'SELECT 1',
  'CREATE INDEX idx_user_coin ON gas_refill_log (user_id, coin_type);'
));
PREPARE createIndexIfNotExists FROM @preparedStatement;
EXECUTE createIndexIfNotExists;
DEALLOCATE PREPARE createIndexIfNotExists;

-- ========================================
-- 완료 메시지
-- ========================================

SELECT '✅ BIC BANG 메인넷 통합 데이터베이스 스키마 적용 완료!' AS message;





