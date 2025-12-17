USE torocus;

-- user_login_log
CREATE TABLE IF NOT EXISTS `user_login_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `uid` bigint(20) DEFAULT NULL COMMENT '用户id',
  `ip` varchar(255) DEFAULT NULL COMMENT '登录ip',
  `browser` varchar(255) DEFAULT NULL COMMENT '浏览器',
  `is_success` int(1) DEFAULT NULL COMMENT '是否成功 0失败 1成功',
  `try_pwd` varchar(255) DEFAULT NULL COMMENT '尝试密码',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `created` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户登录日志';

-- comm_operate_log
CREATE TABLE IF NOT EXISTS `comm_operate_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `operator` varchar(255) DEFAULT NULL COMMENT '操作人',
  `ip` varchar(255) DEFAULT NULL COMMENT '操作ip',
  `api` varchar(255) DEFAULT NULL COMMENT '操作api',
  `params` text COMMENT '参数',
  `created` datetime DEFAULT NULL,
  `operator_from` varchar(255) DEFAULT NULL COMMENT '操作来源',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通用操作日志';

-- user_wallet
CREATE TABLE IF NOT EXISTS `user_wallet` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `uid` bigint(20) DEFAULT NULL COMMENT '用户id',
  `balance` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '总余额',
  `frozen_amount` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '冻结金额',
  `created` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `modified` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `version` bigint(20) DEFAULT '1' COMMENT '版本号',
  `bit_eth` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT 'eth余额',
  `bit_btc` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT 'btc余额',
  `bit_eth_addr` varchar(128) DEFAULT NULL COMMENT 'eth地址',
  `bit_btc_addr` varchar(128) DEFAULT NULL COMMENT 'btc地址',
  `bit_usdt_erc20` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT 'usdt_erc20余额',
  `bit_usdt_erc20_addr` varchar(128) DEFAULT NULL COMMENT 'usdt_erc20地址',
  `bit_xrp` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT 'xrp余额',
  `bit_xrp_addr` varchar(128) DEFAULT NULL COMMENT 'xrp地址',
  `game_balance` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '游戏余额',
  `rebate_balance` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '返利余额',
  `bit_torocus_trc20` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT 'torocus_trc20余额',
  `bit_torocus_trc20_addr` varchar(128) DEFAULT NULL COMMENT 'torocus_trc20地址',
  `bit_torocus_erc20` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT 'torocus_erc20余额',
  `bit_torocus_erc20_addr` varchar(128) DEFAULT NULL COMMENT 'torocus_erc20地址',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_uid` (`uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户钱包';

-- hot_wallet
CREATE TABLE IF NOT EXISTS `hot_wallet` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `coin_type` varchar(32) NOT NULL COMMENT '코인 타입 (BTC, ETH, TRX, BNB, SOL, USDT_ERC20, USDT_TRC20)',
  `address` varchar(255) NOT NULL COMMENT 'Hot Wallet 주소',
  `public_key` varchar(512) DEFAULT NULL COMMENT '퍼블릭 키',
  `private_key_encrypted` text COMMENT 'AES 암호화된 프라이빗 키',
  `memo` varchar(255) DEFAULT NULL COMMENT '비고',
  `balance` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT 'Hot Wallet 캐시 잔액',
  `status` tinyint(1) DEFAULT '1' COMMENT '1=사용, 0=비활성',
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `modified` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_coin_type` (`coin_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='플랫폼 Hot Wallet 관리';

-- deposit_address_mapping
CREATE TABLE IF NOT EXISTS `deposit_address_mapping` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `coin_type` varchar(32) NOT NULL,
  `external_address` varchar(255) NOT NULL,
  `asset_code` varchar(64) DEFAULT NULL COMMENT '지갑 잔액 코드 (예: USDT_ERC20)',
  `memo` varchar(255) DEFAULT NULL,
  `status` tinyint(1) DEFAULT '1',
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `modified` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_coin_address` (`coin_type`,`external_address`),
  KEY `idx_user_coin` (`user_id`,`coin_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='입금 주소 매핑 (외부 주소 -> 사용자)';

-- hot_wallet_deposit_log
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

-- tf_user_wallet_generate
CREATE TABLE IF NOT EXISTS `tf_user_wallet_generate` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `vaild` int(1) DEFAULT NULL,
  `bit_name` varchar(255) DEFAULT NULL COMMENT '币种',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `public_key` text COMMENT '公钥',
  `private_key` text COMMENT '私钥',
  `password` varchar(255) DEFAULT NULL COMMENT '密码',
  `name` varchar(255) DEFAULT NULL COMMENT '名称',
  `words` text COMMENT '助记词',
  `create_by` varchar(255) DEFAULT NULL,
  `update_by` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- cg_user_wallet
CREATE TABLE IF NOT EXISTS `cg_user_wallet` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `uid` bigint(20) DEFAULT NULL,
  `chain_type` varchar(255) DEFAULT NULL,
  `token_symbol` varchar(255) DEFAULT NULL,
  `token_address` varchar(255) DEFAULT NULL,
  `token_publickey` text,
  `token_privatekey` text,
  `user_type` int(1) DEFAULT NULL,
  `wallet_balance` decimal(36,18) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- cg_user_assets
CREATE TABLE IF NOT EXISTS `cg_user_assets` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `record_usdt` decimal(36,18) DEFAULT NULL,
  `freeze_usdt` decimal(36,18) DEFAULT NULL,
  `iap_recharge_amount` decimal(36,18) DEFAULT NULL,
  `coin_type` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- chat_conversation
CREATE TABLE IF NOT EXISTS `chat_conversation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` varchar(16) NOT NULL COMMENT 'DIRECT, GROUP',
  `title` varchar(255) DEFAULT NULL,
  `avatar_url` varchar(512) DEFAULT NULL,
  `created_by` bigint(20) NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_chat_conversation_type` (`type`),
  KEY `idx_chat_conversation_updated` (`updated_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅 대화방';

-- chat_conversation_member
CREATE TABLE IF NOT EXISTS `chat_conversation_member` (
  `conversation_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `role` varchar(16) DEFAULT 'MEMBER',
  `joined_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `muted_until` datetime DEFAULT NULL,
  `last_read_message_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`conversation_id`, `user_id`),
  KEY `idx_chat_member_user` (`user_id`),
  CONSTRAINT `fk_chat_member_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `chat_conversation` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅방 멤버';

-- chat_message
CREATE TABLE IF NOT EXISTS `chat_message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `conversation_id` bigint(20) NOT NULL,
  `sender_id` bigint(20) NOT NULL,
  `message_type` varchar(32) NOT NULL,
  `content` text,
  `media_uri` varchar(512) DEFAULT NULL,
  `kafka_offset` bigint(20) DEFAULT NULL,
  `client_message_id` varchar(128) DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_chat_message_client` (`client_message_id`),
  KEY `idx_chat_message_conv` (`conversation_id`),
  KEY `idx_chat_message_sender` (`sender_id`),
  CONSTRAINT `fk_chat_message_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `chat_conversation` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅 메시지';

-- chat_message_status
CREATE TABLE IF NOT EXISTS `chat_message_status` (
  `message_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `delivered_at` datetime DEFAULT NULL,
  `read_at` datetime DEFAULT NULL,
  PRIMARY KEY (`message_id`, `user_id`),
  KEY `idx_chat_status_user` (`user_id`),
  CONSTRAINT `fk_chat_status_message` FOREIGN KEY (`message_id`) REFERENCES `chat_message` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅 메시지 상태';

-- chat_message_report
CREATE TABLE IF NOT EXISTS `chat_message_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `conversation_id` bigint(20) NOT NULL,
  `message_id` bigint(20) NOT NULL,
  `reporter_id` bigint(20) NOT NULL,
  `accused_user_id` bigint(20) DEFAULT NULL,
  `reason` varchar(255) NOT NULL,
  `evidence` text DEFAULT NULL,
  `status` varchar(32) DEFAULT 'PENDING',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `handled_at` datetime DEFAULT NULL,
  `handled_by` bigint(20) DEFAULT NULL,
  `resolution` text DEFAULT NULL,
  `notified_at` datetime DEFAULT NULL,
  `notification_channel` varchar(64) DEFAULT NULL,
  `notification_message` text DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_report_conversation` (`conversation_id`),
  KEY `idx_report_message` (`message_id`),
  KEY `idx_report_reporter` (`reporter_id`),
  KEY `idx_report_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅 신고 이력';

-- chat_user_block
CREATE TABLE IF NOT EXISTS `chat_user_block` (
  `blocker_id` bigint(20) NOT NULL,
  `blocked_id` bigint(20) NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`blocker_id`, `blocked_id`),
  KEY `idx_block_blocked` (`blocked_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅 사용자 차단 관계';

-- chat_media_asset
CREATE TABLE IF NOT EXISTS `chat_media_asset` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `uploader_id` bigint(20) NOT NULL,
  `conversation_id` bigint(20) DEFAULT NULL,
  `message_id` bigint(20) DEFAULT NULL,
  `media_type` varchar(32) NOT NULL,
  `file_name` varchar(255) DEFAULT NULL,
  `content_type` varchar(128) DEFAULT NULL,
  `size_bytes` bigint(20) DEFAULT NULL,
  `storage_key` varchar(512) NOT NULL,
  `checksum_sha256` varchar(128) DEFAULT NULL,
  `status` varchar(32) DEFAULT 'PENDING',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `expires_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_media_uploader` (`uploader_id`),
  KEY `idx_media_message` (`message_id`),
  KEY `idx_media_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅 미디어 자산 메타데이터';


