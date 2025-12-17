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

-- user_friend
CREATE TABLE IF NOT EXISTS `user_friend` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `uid` bigint(20) DEFAULT NULL COMMENT '用户id',
  `fid` bigint(20) DEFAULT NULL COMMENT '好友用户id',
  `note` varchar(255) DEFAULT NULL COMMENT '备注',
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `modifyed` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `mute` int(1) DEFAULT 0 COMMENT '是否静音 0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_uid` (`uid`),
  KEY `idx_fid` (`fid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友关系';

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

-- user_wallet_log
CREATE TABLE IF NOT EXISTS `user_wallet_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` varchar(64) DEFAULT NULL COMMENT '流水类型',
  `uid` bigint(20) DEFAULT NULL COMMENT '用户id',
  `amount` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '金额',
  `balance` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '余额',
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_uid_type` (`uid`,`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户钱包流水';

-- out_game (minimal fields used by joins)
CREATE TABLE IF NOT EXISTS `out_game` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外部游戏';

-- out_game_ogl_bill
CREATE TABLE IF NOT EXISTS `out_game_ogl_bill` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `matchid` varchar(255) DEFAULT NULL,
  `matchname` varchar(255) DEFAULT NULL,
  `game_id` bigint(20) DEFAULT NULL,
  `game_sn` varchar(255) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `consume` decimal(36,18) DEFAULT '0.000000000000000000',
  `win` decimal(36,18) DEFAULT '0.000000000000000000',
  `mstatus` int(11) DEFAULT NULL,
  `state` int(11) DEFAULT NULL,
  `gmt_create_ydstr` varchar(32) DEFAULT NULL,
  `gmt_create_ydmstr` varchar(32) DEFAULT NULL,
  `gmt_create` datetime DEFAULT CURRENT_TIMESTAMP,
  `gmt_modified` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_game` (`game_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外部游戏账单';

-- user_game_log
CREATE TABLE IF NOT EXISTS `user_game_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `msg_id` varchar(64) DEFAULT NULL,
  `start_uid` bigint(20) DEFAULT NULL,
  `rec_uid` bigint(20) DEFAULT NULL,
  `type` varchar(64) DEFAULT NULL,
  `deposit_amount` decimal(36,18) DEFAULT '0.000000000000000000',
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `start_uid_score` int(11) DEFAULT NULL,
  `rec_uid_score` int(11) DEFAULT NULL,
  `win_uid` bigint(20) DEFAULT NULL,
  `loss_uid` bigint(20) DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `game_name` varchar(255) DEFAULT NULL,
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `modified` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `exp_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_start_uid` (`start_uid`),
  KEY `idx_rec_uid` (`rec_uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户游戏记录';

-- user_complaint
CREATE TABLE IF NOT EXISTS `user_complaint` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `uid` bigint(20) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `content` text,
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_uid` (`uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户投诉';

-- user_complaint_data
CREATE TABLE IF NOT EXISTS `user_complaint_data` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `complaint_id` bigint(20) DEFAULT NULL,
  `key_` varchar(64) DEFAULT NULL,
  `val` text,
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_complaint` (`complaint_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户投诉附加数据';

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
  `asset_code` varchar(64) DEFAULT NULL,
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


-- advert (广告主表)
CREATE TABLE IF NOT EXISTS `advert` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` int(11) DEFAULT 1 COMMENT '类型',
  `status` int(11) DEFAULT 1 COMMENT '状态',
  `is_delete` int(1) DEFAULT 0,
  `seq` int(11) DEFAULT 0,
  `gmt_create` datetime DEFAULT CURRENT_TIMESTAMP,
  `gmt_modified` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='广告主表';

-- advert_media (广告素材表)
CREATE TABLE IF NOT EXISTS `advert_media` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `advert_id` bigint(20) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `img_url` varchar(512) DEFAULT NULL,
  `jump_url` varchar(512) DEFAULT NULL,
  `is_delete` int(1) DEFAULT 0,
  `gmt_create` datetime DEFAULT CURRENT_TIMESTAMP,
  `gmt_modified` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_advert` (`advert_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='广告素材表';

-- =====================================================
-- group (群组表) — 对应 GroupMapper.groupMap 所需字段
-- =====================================================
CREATE TABLE IF NOT EXISTS `group` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL COMMENT '群名称',
  `img` varchar(512) DEFAULT NULL COMMENT '群头像',
  `creator` bigint(20) DEFAULT NULL COMMENT '创建者ID',
  `owner` bigint(20) DEFAULT NULL COMMENT '群主ID',
  `levels` int(11) DEFAULT NULL COMMENT '级别',
  `attributes` varchar(1024) DEFAULT NULL COMMENT '扩展属性(JSON)',
  `notice` text COMMENT '群公告',
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `modifyed` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `status` int(11) DEFAULT 1,
  `is_del` int(1) DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='群组表';

-- =====================================================
-- group_members (群成员表) — 兼容 Mapper 使用的列
-- =====================================================
CREATE TABLE IF NOT EXISTS `group_members` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `group_id` bigint(20) DEFAULT NULL COMMENT '群ID',
  `uid` bigint(20) DEFAULT NULL COMMENT '用户ID',
  `q_name` varchar(255) DEFAULT NULL COMMENT '群内昵称',
  `mute` int(1) DEFAULT 0 COMMENT '是否静音 0否 1是',
  `manager_flag` int(1) DEFAULT 0 COMMENT '是否管理员 0否 1是',
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `modifyed` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_group` (`group_id`),
  KEY `idx_uid` (`uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='群成员表';

-- =====================================================
-- user_group_address_book (用户群通讯录) — Mapper 明确依赖
-- =====================================================
CREATE TABLE IF NOT EXISTS `user_group_address_book` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `group_id` bigint(20) DEFAULT NULL,
  `uid` bigint(20) DEFAULT NULL,
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_group` (`group_id`),
  KEY `idx_uid` (`uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户群通讯录';

-- sys_user（后台用户）— 满足 SysUserMapper 所需字段
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `account` varchar(255) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `salt` varchar(64) DEFAULT NULL,
  `nickname` varchar(50) DEFAULT NULL,
  `last_login_ip` varchar(45) DEFAULT NULL,
  `last_login_time` datetime DEFAULT NULL,
  `status` int(11) DEFAULT 1,
  `is_delete` int(1) DEFAULT 0,
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `modifyed` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `type` int(11) DEFAULT 1,
  `invite_code` varchar(10) DEFAULT NULL,
  `agency_id` bigint(20) DEFAULT NULL,
  `rebate_rate` decimal(10,2) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台用户';

-- sys_user_login_log（后台用户登录日志）— 满足 SysUserLoginLogMapper
CREATE TABLE IF NOT EXISTS `sys_user_login_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `uid` bigint(20) DEFAULT NULL,
  `nickname` varchar(255) DEFAULT NULL,
  `ip` varchar(45) DEFAULT NULL,
  `browser` varchar(255) DEFAULT NULL,
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `is_success` int(1) DEFAULT 0,
  `try_pwd` varchar(255) DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_uid` (`uid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='后台用户登录日志';

-- sys_user_rebate_log（代理分成流水）— 满足 SysUserRebateLogMapper 查询
CREATE TABLE IF NOT EXISTS `sys_user_rebate_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` varchar(16) DEFAULT NULL COMMENT '类型:pf/d1/d2',
  `game_sn` varchar(64) DEFAULT NULL COMMENT '游戏编码',
  `game_id` bigint(20) DEFAULT NULL COMMENT '游戏ID',
  `game_name` varchar(255) DEFAULT NULL COMMENT '游戏名称',
  `s_user_id` bigint(20) DEFAULT NULL COMMENT '代理用户ID',
  `c_user_id` bigint(20) DEFAULT NULL COMMENT '玩家ID',
  `c_user_phone` varchar(32) DEFAULT NULL COMMENT '玩家手机号',
  `base_amount` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '计算基数金额',
  `rebate_rate` decimal(10,4) DEFAULT '0.0000' COMMENT '提成比例',
  `rc_amount` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '返利金额',
  `remarks` varchar(255) DEFAULT NULL COMMENT '备注',
  `status` int(11) DEFAULT 0 COMMENT '入账状态:0待入账 1已入账',
  `txstatus` int(11) DEFAULT 0 COMMENT '提现状态:0待提现 1已提现',
  `gmt_create` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_create_ydstr` varchar(32) DEFAULT NULL COMMENT '创建时间yyyy-mm',
  `gmt_create_ydmstr` varchar(32) DEFAULT NULL COMMENT '创建时间yyyy-mm-dd',
  `gmt_modified` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `rc_id` bigint(20) DEFAULT NULL COMMENT '结算用户ID',
  `bill_id` bigint(20) DEFAULT NULL COMMENT '关联账单ID',
  `game_from` varchar(16) DEFAULT NULL COMMENT '游戏来源 in/out',
  PRIMARY KEY (`id`),
  KEY `idx_s_user` (`s_user_id`),
  KEY `idx_c_user` (`c_user_id`),
  KEY `idx_type` (`type`),
  KEY `idx_rc_id` (`rc_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代理分成流水';

-- sys_user_apply（代理申请记录）— 供 SysUserApplyMapper 使用
CREATE TABLE IF NOT EXISTS `sys_user_apply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sys_user_id` bigint(20) DEFAULT NULL COMMENT '申请人ID',
  `apply_type` int(11) DEFAULT NULL COMMENT '申请类型',
  `apply_phone` varchar(64) DEFAULT NULL COMMENT '申请手机号',
  `apply_nickname` varchar(255) DEFAULT NULL COMMENT '申请昵称',
  `rebate_rate` decimal(10,4) DEFAULT '0.0000' COMMENT '申请返利比例',
  `operator` varchar(64) DEFAULT NULL COMMENT '提交人ID',
  `operator_name` varchar(255) DEFAULT NULL COMMENT '提交人名称',
  `audit_operator` varchar(64) DEFAULT NULL COMMENT '审核人ID',
  `audit_operator_name` varchar(255) DEFAULT NULL COMMENT '审核人名称',
  `audit_remark` varchar(512) DEFAULT NULL COMMENT '审核备注',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `status` int(11) DEFAULT 0 COMMENT '状态:0待审核 1已审核',
  `gmt_create` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `gmt_modified` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_sys_user` (`sys_user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代理申请记录';

-- red_packets_private（好友红包）— 满足 RedPacketsPrivateMapper 查询
CREATE TABLE IF NOT EXISTS `red_packets_private` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `chat_private_log_id` bigint(20) DEFAULT NULL COMMENT '聊天记录ID',
  `uid` bigint(20) DEFAULT NULL COMMENT '发送人',
  `ruid` bigint(20) DEFAULT NULL COMMENT '接收人',
  `send_uid` bigint(20) DEFAULT NULL COMMENT '发送人用户ID',
  `rec_uid` bigint(20) DEFAULT NULL COMMENT '接收人用户ID',
  `amount` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '红包金额',
  `message` varchar(255) DEFAULT NULL COMMENT '留言',
  `status` varchar(32) DEFAULT 'wait' COMMENT '状态:wait/receive/expire',
  `expire_time` datetime DEFAULT NULL COMMENT '失效时间',
  `created` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `modifyed` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_chat_log` (`chat_private_log_id`),
  KEY `idx_uid` (`uid`),
  KEY `idx_ruid` (`ruid`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友红包';

-- user_wallet_bit_gjkgf_log（平台奖励聚合流水）— Admin 汇总用
CREATE TABLE IF NOT EXISTS `user_wallet_bit_gjkgf_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `amount` decimal(36,18) DEFAULT 0,
  `status` varchar(32) DEFAULT NULL,
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台奖励聚合流水日志';

-- 채팅 인프라 개편 (KakaoTalk 스타일)
CREATE TABLE IF NOT EXISTS `chat_conversation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` varchar(16) NOT NULL COMMENT 'DIRECT, GROUP',
  `title` varchar(255) DEFAULT NULL,
  `avatar_url` varchar(512) DEFAULT NULL,
  `created_by` bigint(20) NOT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_chat_conversation_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅방 메타데이터';

CREATE TABLE IF NOT EXISTS `chat_conversation_member` (
  `conversation_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `role` varchar(16) NOT NULL DEFAULT 'MEMBER',
  `joined_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `muted_until` datetime DEFAULT NULL,
  `last_read_message_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`conversation_id`, `user_id`),
  KEY `idx_chat_member_user` (`user_id`),
  CONSTRAINT `fk_chat_member_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `chat_conversation` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅방 멤버십';

CREATE TABLE IF NOT EXISTS `chat_message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `conversation_id` bigint(20) NOT NULL,
  `sender_id` bigint(20) NOT NULL,
  `message_type` varchar(32) NOT NULL,
  `content` json NOT NULL,
  `media_uri` varchar(512) DEFAULT NULL,
  `kafka_offset` bigint(20) DEFAULT NULL,
  `client_message_id` varchar(128) DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_chat_message_client` (`client_message_id`),
  KEY `idx_chat_message_conversation` (`conversation_id`,`created_at`),
  CONSTRAINT `fk_chat_message_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `chat_conversation` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅 메시지 저장';

CREATE TABLE IF NOT EXISTS `chat_message_status` (
  `message_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `delivered_at` datetime DEFAULT NULL,
  `read_at` datetime DEFAULT NULL,
  PRIMARY KEY (`message_id`, `user_id`),
  CONSTRAINT `fk_chat_status_message` FOREIGN KEY (`message_id`) REFERENCES `chat_message` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='메시지 읽음/전달 상태';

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
  KEY `idx_report_status` (`status`),
  CONSTRAINT `fk_report_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `chat_conversation` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_report_message` FOREIGN KEY (`message_id`) REFERENCES `chat_message` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='채팅 신고 이력';

-- user_wallet_bitts_log（用户钱包币种转账日志）— 满足 UserWalletBittsLogMapper 查询
CREATE TABLE IF NOT EXISTS `user_wallet_bitts_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `from_uid` bigint(20) DEFAULT NULL COMMENT '转出用户ID',
  `to_uid` bigint(20) DEFAULT NULL COMMENT '转入用户ID',
  `bit_name` varchar(64) DEFAULT NULL COMMENT '币种名称',
  `bit_amount` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '转账金额',
  `service_amount` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '服务费金额',
  `from_addr` varchar(255) DEFAULT NULL COMMENT '转出地址',
  `to_addr` varchar(255) DEFAULT NULL COMMENT '转入地址',
  `service_addr` varchar(255) DEFAULT NULL COMMENT '服务费地址',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `status` varchar(32) DEFAULT NULL COMMENT '状态',
  `type` varchar(32) DEFAULT NULL COMMENT '类型',
  `inout_type` varchar(32) DEFAULT NULL COMMENT '收支类型',
  `hash` varchar(255) DEFAULT NULL COMMENT '交易哈希',
  `gjstatus` varchar(32) DEFAULT NULL COMMENT '归集状态',
  `kgf_amount` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '矿工费金额',
  `final_amount` decimal(36,18) DEFAULT '0.000000000000000000' COMMENT '到账金额',
  `created` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `modifyed` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_from_uid` (`from_uid`),
  KEY `idx_to_uid` (`to_uid`),
  KEY `idx_hash` (`hash`),
  KEY `idx_inout_type` (`inout_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户钱包币种转账日志';

-- user_apply_log（好友/群申请记录）— 好友模块依赖
CREATE TABLE IF NOT EXISTS `user_apply_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `type` int(11) DEFAULT 0 COMMENT '0 好友申请 1 群申请',
  `uid` bigint(20) DEFAULT NULL COMMENT '发起者用户ID',
  `fid` bigint(20) DEFAULT NULL COMMENT '好友ID(好友申请用)',
  `group_id` bigint(20) DEFAULT NULL COMMENT '群ID(群申请用)',
  `note` varchar(255) DEFAULT NULL COMMENT '备注',
  `remark` varchar(255) DEFAULT NULL COMMENT '说明',
  `status` int(11) DEFAULT 0 COMMENT '0 待处理 1 同意 2 拒绝',
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `modifyed` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_uid` (`uid`),
  KEY `idx_fid` (`fid`),
  KEY `idx_group` (`group_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友/群申请记录';

-- =====================================================
-- user_device_token（设备推送令牌）— 保存 FCM/APNs 令牌
-- =====================================================
CREATE TABLE IF NOT EXISTS `user_device_token` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `uid` bigint(20) DEFAULT NULL,
  `platform` varchar(32) DEFAULT 'android',
  `token` varchar(512) DEFAULT NULL,
  `created` datetime DEFAULT CURRENT_TIMESTAMP,
  `modified` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_uid` (`uid`),
  UNIQUE KEY `uk_token` (`token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户设备推送令牌';

-- user_out_game_log（外部游戏日志）— 供用户“我的游戏/收益”等接口查询
CREATE TABLE IF NOT EXISTS `user_out_game_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `game_sn` varchar(64) DEFAULT NULL,
  `gmt_type` int(11) DEFAULT NULL,
  `coin_balance` decimal(36,18) DEFAULT '0.000000000000000000',
  `coin_amount` decimal(36,18) DEFAULT '0.000000000000000000',
  `game_amount` decimal(36,18) DEFAULT '0.000000000000000000',
  `coin_forward` int(11) DEFAULT NULL,
  `log_number` varchar(128) DEFAULT NULL,
  `createtime` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_gsn` (`game_sn`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='外部游戏日志';
