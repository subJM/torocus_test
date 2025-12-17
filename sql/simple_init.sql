-- 간단한 초기화 스크립트
USE torocus;

-- 기본 사용자 테이블
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    phone VARCHAR(20) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    status TINYINT DEFAULT 1,
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 기본 지갑 테이블
CREATE TABLE IF NOT EXISTS user_wallet (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    chain_type VARCHAR(20) NOT NULL,
    coin_type VARCHAR(20) NOT NULL,
    address VARCHAR(100) NOT NULL,
    balance DECIMAL(36,18) DEFAULT 0,
    status TINYINT DEFAULT 1,
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_chain (user_id, chain_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 기본 거래 로그 테이블
CREATE TABLE IF NOT EXISTS sys_transaction_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    tx_hash VARCHAR(100) NOT NULL,
    chain_type VARCHAR(20) NOT NULL,
    amount DECIMAL(36,18) NOT NULL,
    status TINYINT DEFAULT 0,
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_time (user_id, created_time),
    INDEX idx_tx_hash (tx_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 시스템 설정 테이블
CREATE TABLE IF NOT EXISTS sys_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value TEXT NOT NULL,
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 기본 설정 데이터
INSERT IGNORE INTO sys_config (config_key, config_value) VALUES
('system.name', 'Torocus Blockchain Wallet'),
('system.version', '2.0.0'),
('system.environment', 'production');

-- 테스트 사용자 생성
INSERT IGNORE INTO sys_user (phone, password, nickname) VALUES
('admin', SHA2('Admin123', 256), 'Administrator'),
('13800138000', SHA2('Test123', 256), 'Test User');

SELECT 'Database initialization completed!' as message;
