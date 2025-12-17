package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.config.HotWalletConfig;
import com.brsx.torocus.model.HotWallet;
import com.brsx.torocus.service.IHotWalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

/**
 * Hot Wallet 잔액 모니터링 서비스
 */
@Service
public class HotWalletBalanceMonitor {

    private static final Logger logger = LoggerFactory.getLogger(HotWalletBalanceMonitor.class);

    @Resource
    private IHotWalletService hotWalletService;

    /**
     * 5분마다 잔액 점검
     */
    @Scheduled(fixedDelay = 300_000)
    public void monitorBalances() {
        List<HotWallet> wallets = hotWalletService.listAll();
        for (HotWallet wallet : wallets) {
            if (wallet == null || wallet.getCoinType() == null) {
                continue;
            }
            BigDecimal minBalance = HotWalletConfig.getMinBalance(wallet.getCoinType());
            BigDecimal currentBalance = wallet.getBalance();
            if (minBalance == null || currentBalance == null) {
                continue;
            }
            if (currentBalance.compareTo(minBalance) < 0) {
                logger.warn("Hot Wallet 잔액 임계치 경고 - coin: {}, balance: {}, min: {}",
                        wallet.getCoinType(), currentBalance, minBalance);
            } else {
                logger.debug("Hot Wallet 잔액 정상 - coin: {}, balance: {}", wallet.getCoinType(), currentBalance);
            }
        }
    }
}

