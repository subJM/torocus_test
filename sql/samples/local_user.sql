-- Create user table matching backend expectations (simplified but compatible)
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `headimgurl` VARCHAR(255) DEFAULT NULL,
  `nickname` VARCHAR(100) DEFAULT NULL,
  `sex` INT DEFAULT NULL,
  `age` INT DEFAULT NULL,
  `real_name` VARCHAR(100) DEFAULT NULL,
  `reg_ip` VARCHAR(45) DEFAULT NULL,
  `last_login_ip` VARCHAR(45) DEFAULT NULL,
  `last_login_time` DATETIME DEFAULT NULL,
  `status` INT DEFAULT 1,
  `source` INT DEFAULT 1,
  `phone` BIGINT DEFAULT NULL,
  `email` VARCHAR(100) DEFAULT NULL,
  `invite_code` VARCHAR(10) DEFAULT NULL,
  `is_delete` INT DEFAULT 0,
  `password` VARCHAR(255) DEFAULT NULL,
  `pay_password` VARCHAR(255) DEFAULT NULL,
  `created` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `modifyed` DATETIME DEFAULT NULL,
  `signature` TEXT DEFAULT NULL,
  `bitstatus` VARCHAR(10) DEFAULT '1',
  `agency_id` BIGINT DEFAULT NULL,
  `rebate_rate` DECIMAL(10,2) DEFAULT NULL,
  `invite_id` BIGINT DEFAULT NULL,
  `torocus_out_limits` DECIMAL(18,8) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert test user (phone 13800138000, password a1234567 encrypted by AES)
INSERT INTO `user` (nickname,status,source,phone,is_delete,password,created)
VALUES ('TestUser',1,1,13800138000,0,'NkL34JGlJYR4Oin2PzkN6A==',NOW())
ON DUPLICATE KEY UPDATE phone=VALUES(phone);
