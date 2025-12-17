-- ========================================
-- 출금 트랜잭션 테이블에 승인/거절 필드 추가
-- ========================================
USE torocus;

-- withdrawal_transaction 테이블에 승인/거절 필드 추가
-- MySQL 8.0 호환: IF NOT EXISTS 대신 컬럼 존재 여부 확인 후 추가

-- admin_approved_by 컬럼 추가
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'torocus' 
    AND TABLE_NAME = 'withdrawal_transaction' 
    AND COLUMN_NAME = 'admin_approved_by');
SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE `withdrawal_transaction` ADD COLUMN `admin_approved_by` BIGINT NULL COMMENT ''승인한 관리자 ID'' AFTER `created_at`', 
    'SELECT ''admin_approved_by already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- approved_at 컬럼 추가
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'torocus' 
    AND TABLE_NAME = 'withdrawal_transaction' 
    AND COLUMN_NAME = 'approved_at');
SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE `withdrawal_transaction` ADD COLUMN `approved_at` DATETIME NULL COMMENT ''승인 시각'' AFTER `admin_approved_by`', 
    'SELECT ''approved_at already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- rejected_by 컬럼 추가
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'torocus' 
    AND TABLE_NAME = 'withdrawal_transaction' 
    AND COLUMN_NAME = 'rejected_by');
SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE `withdrawal_transaction` ADD COLUMN `rejected_by` BIGINT NULL COMMENT ''거절한 관리자 ID'' AFTER `approved_at`', 
    'SELECT ''rejected_by already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- rejected_at 컬럼 추가
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'torocus' 
    AND TABLE_NAME = 'withdrawal_transaction' 
    AND COLUMN_NAME = 'rejected_at');
SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE `withdrawal_transaction` ADD COLUMN `rejected_at` DATETIME NULL COMMENT ''거절 시각'' AFTER `rejected_by`', 
    'SELECT ''rejected_at already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- rejection_reason 컬럼 추가
SET @col_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = 'torocus' 
    AND TABLE_NAME = 'withdrawal_transaction' 
    AND COLUMN_NAME = 'rejection_reason');
SET @sql = IF(@col_exists = 0, 
    'ALTER TABLE `withdrawal_transaction` ADD COLUMN `rejection_reason` TEXT NULL COMMENT ''거절 사유'' AFTER `rejected_at`', 
    'SELECT ''rejection_reason already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 인덱스 추가 (관리자 ID로 검색 최적화)
SET @idx_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'torocus' 
    AND TABLE_NAME = 'withdrawal_transaction' 
    AND INDEX_NAME = 'idx_admin_approved_by');
SET @sql = IF(@idx_exists = 0, 
    'CREATE INDEX `idx_admin_approved_by` ON `withdrawal_transaction` (`admin_approved_by`)', 
    'SELECT ''idx_admin_approved_by already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = 'torocus' 
    AND TABLE_NAME = 'withdrawal_transaction' 
    AND INDEX_NAME = 'idx_rejected_by');
SET @sql = IF(@idx_exists = 0, 
    'CREATE INDEX `idx_rejected_by` ON `withdrawal_transaction` (`rejected_by`)', 
    'SELECT ''idx_rejected_by already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 기존 pending 상태의 트랜잭션은 승인 정보가 없음을 명시
-- (이미 처리된 트랜잭션은 그대로 유지)
