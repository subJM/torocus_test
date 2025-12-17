-- 6개 코인 입금 주소 더미 데이터 추가
-- USDT(TRC20), TRX, ETH, BTC, BNB, SOL

-- 사용자 ID 1의 지갑 주소 업데이트
UPDATE `user_wallet` SET
    `bit_usdt_erc20_addr` = 'TR7NHqjeKQxGTCi8q8ZY4pL8otSzgjLj6t',  -- USDT TRC20 (더미)
    `bit_trx_addr` = 'TXYZf8RM6Ea6avz6G8B1fPx3J4a9qb7yCx',              -- TRX (더미)
    `bit_eth_addr` = '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb0',      -- ETH (더미)
    `bit_btc_addr` = '1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa',              -- BTC (더미)
    `bit_bnb_addr` = '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb0',      -- BNB (더미)
    `bit_sol_addr` = '7EqQdEUzykQCz4u5Pc9Ec8LPvHJhGxK7j3gYt5vzqC3S'       -- SOL (더미)
WHERE `uid` = 1;

-- 사용자가 없는 경우 새로 생성
INSERT INTO `user_wallet` (`uid`, `balance`, `frozen_amount`, `created`, `modified`, `version`,
    `bit_usdt_erc20`, `bit_usdt_erc20_addr`,
    `bit_trx`, `bit_trx_addr`,
    `bit_eth`, `bit_eth_addr`,
    `bit_btc`, `bit_btc_addr`,
    `bit_bnb`, `bit_bnb_addr`,
    `bit_sol`, `bit_sol_addr`,
    `game_balance`, `rebate_balance`)
SELECT 1, 0.000000, 0.000000, NOW(), NOW(), 1,
    100.000000, 'TR7NHqjeKQxGTCi8q8ZY4pL8otSzgjLj6t',  -- USDT TRC20
    50.000000, 'TXYZf8RM6Ea6avz6G8B1fPx3J4a9qb7yCx',          -- TRX
    1.500000, '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb0',    -- ETH
    0.025000, '1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa',            -- BTC
    0.500000, '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb0',    -- BNB
    10.000000, '7EqQdEUzykQCz4u5Pc9Ec8LPvHJhGxK7j3gYt5vzqC3S', -- SOL
    0.000000, 0.000000
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `user_wallet` WHERE `uid` = 1);

-- 사용자 ID 2의 지갑 주소 업데이트
UPDATE `user_wallet` SET
    `bit_usdt_erc20_addr` = 'TKHuVq1oKVruCGLvqVexFs6dawKv6fQgFs',  -- USDT TRC20
    `bit_trx_addr` = 'TYZXf9RM7Fa7bwz7H9C2gQy4K5b0rc8zDy',
    `bit_eth_addr` = '0x8B3192f2F7C8cFb3b5C3dD9A2b5e8C9d1A2b3c4D',
    `bit_btc_addr` = '3J98t1WpEZ73CNmYviecrnyiWrnqRhWNLy',
    `bit_bnb_addr` = '0x8B3192f2F7C8cFb3b5C3dD9A2b5e8C9d1A2b3c4D',
    `bit_sol_addr` = '9FqRdFVzykRDz5v6Qd0Fd9Fc9MQwIKihK8kHZu6wD4T'
WHERE `uid` = 2;

-- 사용자 ID 10001692 (샘플 데이터에 있는 경우)
UPDATE `user_wallet` SET
    `bit_usdt_erc20_addr` = COALESCE(`bit_usdt_erc20_addr`, 'TR7NHqjeKQxGTCi8q8ZY4pL8otSzgjLj6t'),  -- USDT TRC20
    `bit_trx_addr` = COALESCE(`bit_trx_addr`, 'TXYZf8RM6Ea6avz6G8B1fPx3J4a9qb7yCx'),
    `bit_eth_addr` = COALESCE(`bit_eth_addr`, '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb0'),
    `bit_btc_addr` = COALESCE(`bit_btc_addr`, '1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa'),
    `bit_bnb_addr` = COALESCE(`bit_bnb_addr`, '0x742d35Cc6634C0532925a3b844Bc9e7595f0bEb0'),
    `bit_sol_addr` = COALESCE(`bit_sol_addr`, '7EqQdEUzykQCz4u5Pc9Ec8LPvHJhGxK7j3gYt5vzqC3S')
WHERE `uid` = 10001692;

-- 모든 사용자에게 주소가 없으면 더미 주소 추가 (NULL 또는 빈 문자열인 경우)
UPDATE `user_wallet` SET
    `bit_usdt_erc20_addr` = CASE 
        WHEN `bit_usdt_erc20_addr` IS NULL OR `bit_usdt_erc20_addr` = '' 
        THEN CONCAT('T', SUBSTRING(MD5(CONCAT('USDT_TRC20', `uid`)), 1, 33))  -- TRC20 형식
        ELSE `bit_usdt_erc20_addr`
    END,
    `bit_trx_addr` = CASE 
        WHEN `bit_trx_addr` IS NULL OR `bit_trx_addr` = '' 
        THEN CONCAT('T', SUBSTRING(MD5(CONCAT('TRX', `uid`)), 1, 33))
        ELSE `bit_trx_addr`
    END,
    `bit_eth_addr` = CASE 
        WHEN `bit_eth_addr` IS NULL OR `bit_eth_addr` = '' 
        THEN CONCAT('0x', SUBSTRING(MD5(CONCAT('ETH', `uid`)), 1, 40))
        ELSE `bit_eth_addr`
    END,
    `bit_btc_addr` = CASE 
        WHEN `bit_btc_addr` IS NULL OR `bit_btc_addr` = '' 
        THEN CONCAT('1', SUBSTRING(MD5(CONCAT('BTC', `uid`)), 1, 33))
        ELSE `bit_btc_addr`
    END,
    `bit_bnb_addr` = CASE 
        WHEN `bit_bnb_addr` IS NULL OR `bit_bnb_addr` = '' 
        THEN CONCAT('0x', SUBSTRING(MD5(CONCAT('BNB', `uid`)), 1, 40))
        ELSE `bit_bnb_addr`
    END,
    `bit_sol_addr` = CASE 
        WHEN `bit_sol_addr` IS NULL OR `bit_sol_addr` = '' 
        THEN SUBSTRING(MD5(CONCAT('SOL', `uid`)), 1, 44)
        ELSE `bit_sol_addr`
    END
WHERE `uid` IS NOT NULL;

-- 확인 쿼리
SELECT `uid`, 
    `bit_usdt_erc20`, `bit_usdt_erc20_addr`,
    `bit_trx`, `bit_trx_addr`,
    `bit_eth`, `bit_eth_addr`,
    `bit_btc`, `bit_btc_addr`,
    `bit_bnb`, `bit_bnb_addr`,
    `bit_sol`, `bit_sol_addr`
FROM `user_wallet` 
WHERE `uid` IN (1, 2, 10001692)
LIMIT 10;

