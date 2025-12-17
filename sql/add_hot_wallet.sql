USE torocus;

-- Hot Wallet 테이블 신규 생성 (중앙화 지갑)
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

