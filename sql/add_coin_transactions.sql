-- ETH 입출금 거래 추가
INSERT INTO user_wallet_log (uid, type, amount, balance, created) VALUES
(1, 'bit_eth_add', 0.5, 0.5, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(1, 'bit_eth_dec', 0.2, 0.3, DATE_SUB(NOW(), INTERVAL 8 DAY)),
(1, 'bit_eth_add', 1.0, 1.3, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(1, 'bit_eth_dec', 0.5, 0.8, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(1, 'bit_eth_add', 0.3, 1.1, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1, 'bit_eth_dec', 0.1, 1.0, NOW());

-- BTC 입출금 거래 추가
INSERT INTO user_wallet_log (uid, type, amount, balance, created) VALUES
(1, 'bit_btc_add', 0.01, 0.01, DATE_SUB(NOW(), INTERVAL 12 DAY)),
(1, 'bit_btc_dec', 0.005, 0.005, DATE_SUB(NOW(), INTERVAL 9 DAY)),
(1, 'bit_btc_add', 0.02, 0.025, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(1, 'bit_btc_dec', 0.01, 0.015, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(1, 'bit_btc_add', 0.015, 0.03, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1, 'bit_btc_dec', 0.005, 0.025, NOW());

-- BNB 입출금 거래 추가
INSERT INTO user_wallet_log (uid, type, amount, balance, created) VALUES
(1, 'bit_bnb_add', 5.0, 5.0, DATE_SUB(NOW(), INTERVAL 11 DAY)),
(1, 'bit_bnb_dec', 2.0, 3.0, DATE_SUB(NOW(), INTERVAL 7 DAY)),
(1, 'bit_bnb_add', 10.0, 13.0, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(1, 'bit_bnb_dec', 3.0, 10.0, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(1, 'bit_bnb_add', 5.0, 15.0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1, 'bit_bnb_dec', 2.0, 13.0, NOW());

-- SOL 입출금 거래 추가
INSERT INTO user_wallet_log (uid, type, amount, balance, created) VALUES
(1, 'bit_sol_add', 10.0, 10.0, DATE_SUB(NOW(), INTERVAL 13 DAY)),
(1, 'bit_sol_dec', 3.0, 7.0, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(1, 'bit_sol_add', 20.0, 27.0, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(1, 'bit_sol_dec', 7.0, 20.0, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(1, 'bit_sol_add', 15.0, 35.0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1, 'bit_sol_dec', 5.0, 30.0, NOW());

