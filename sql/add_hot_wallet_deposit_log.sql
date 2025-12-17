USE torocus;

CREATE TABLE IF NOT EXISTS `deposit_address_mapping` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `coin_type` varchar(32) NOT NULL,
  `external_address` varchar(255) NOT NULL,
  `asset_code` varchar(64) DEFAULT NULL,
  `memo` varchar(255) DEFAULT NULL,
  `status` tinyint(1) DEFAULT '1',
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `modified` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_coin_address` (`coin_type`,`external_address`),
  KEY `idx_user_coin` (`user_id`,`coin_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='입금 주소 매핑 (외부 주소 -> 사용자)';

CREATE TABLE IF NOT EXISTS `hot_wallet_deposit_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `coin_type` varchar(32) NOT NULL,
  `tx_hash` varchar(255) NOT NULL,
  `from_address` varchar(255) NOT NULL,
  `to_address` varchar(255) NOT NULL,
  `amount` decimal(36,18) NOT NULL,
  `block_number` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `status` varchar(32) DEFAULT 'pending',
  `memo` varchar(255) DEFAULT NULL,
  `raw_payload` text,
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_coin_txhash` (`coin_type`,`tx_hash`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Hot Wallet 입금 로그';

