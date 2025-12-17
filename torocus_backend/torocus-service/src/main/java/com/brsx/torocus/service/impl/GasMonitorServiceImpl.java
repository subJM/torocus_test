package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.constant.GasConfig;
import com.brsx.torocus.service.GasMonitorService;
import com.brsx.torocus.service.GasRefillService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 가스 잔고 실시간 모니터링 서비스
 */
@Service
public class GasMonitorServiceImpl implements GasMonitorService {
    
    private static final Logger logger = LoggerFactory.getLogger(GasMonitorServiceImpl.class);
    
    @Resource
    private GasRefillService gasRefillService;
    
    /**
     * 마스터 지갑 잔고 체크 (1분마다)
     */
    @Override
    @Scheduled(fixedDelay = 60000) // 60초 = 1분
    public void checkMasterWalletBalances() {
        logger.debug("🔍 마스터 지갑 잔고 체크 시작...");
        
        try {
            // TRX 마스터 지갑 체크
            checkTrxMasterBalance();
            
            // ETH 마스터 지갑 체크
            checkEthMasterBalance();
            
            // BNB 마스터 지갑 체크
            checkBnbMasterBalance();
            
            // SOL 마스터 지갑 체크
            checkSolMasterBalance();
            
            logger.debug("✅ 마스터 지갑 잔고 체크 완료");
        } catch (Exception e) {
            logger.error("마스터 지갑 잔고 체크 오류: " + e.getMessage(), e);
        }
    }
    
    /**
     * Hot Wallet 임계값 체크 (10분마다)
     */
    @Override
    @Scheduled(fixedDelay = 600000) // 600초 = 10분
    public void checkHotWalletThresholds() {
        logger.info("📊 Hot Wallet 임계값 체크 시작...");
        
        try {
            // TODO: DB에서 Hot Wallet 잔고 조회 및 임계값 비교
            // SELECT SUM(bit_usdt) FROM user_wallet WHERE ...
            
            logger.info("Hot Wallet 임계값 체크는 실제 DB 연동 후 활성화됩니다.");
            
        } catch (Exception e) {
            logger.error("Hot Wallet 임계값 체크 오류: " + e.getMessage(), e);
        }
    }
    
    private void checkTrxMasterBalance() {
        String masterAddress = GasConfig.getEnvOrDefault(GasConfig.ENV_TRC20_GAS_MASTER_ADDRESS, "");
        
        if (masterAddress.isEmpty()) {
            return;
        }
        
        // TODO: 실제 TRX 잔고 조회 (TronKit 사용)
        // BigDecimal balance = tronKit.getTrxBalance(masterAddress);
        BigDecimal balance = new BigDecimal("100000"); // 더미 값
        
        if (balance.compareTo(GasConfig.TRX_GAS_MASTER_MIN_BALANCE) < 0) {
            logger.warn("⚠️ TRX 마스터 지갑 잔고 부족: {} (최소: {})", 
                balance, GasConfig.TRX_GAS_MASTER_MIN_BALANCE);
            gasRefillService.sendLowBalanceAlert("TRX", balance);
        }
    }
    
    private void checkEthMasterBalance() {
        String masterAddress = GasConfig.getEnvOrDefault(GasConfig.ENV_ETH_GAS_MASTER_ADDRESS, "");
        
        if (masterAddress.isEmpty()) {
            return;
        }
        
        // TODO: 실제 ETH 잔고 조회
        BigDecimal balance = new BigDecimal("10"); // 더미 값
        
        if (balance.compareTo(GasConfig.ETH_GAS_MASTER_MIN_BALANCE) < 0) {
            logger.warn("⚠️ ETH 마스터 지갑 잔고 부족: {} (최소: {})", 
                balance, GasConfig.ETH_GAS_MASTER_MIN_BALANCE);
            gasRefillService.sendLowBalanceAlert("ETH", balance);
        }
    }
    
    private void checkBnbMasterBalance() {
        String masterAddress = GasConfig.getEnvOrDefault(GasConfig.ENV_BNB_GAS_MASTER_ADDRESS, "");
        
        if (masterAddress.isEmpty()) {
            return;
        }
        
        // TODO: 실제 BNB 잔고 조회
        BigDecimal balance = new BigDecimal("100"); // 더미 값
        
        if (balance.compareTo(GasConfig.BNB_GAS_MASTER_MIN_BALANCE) < 0) {
            logger.warn("⚠️ BNB 마스터 지갑 잔고 부족: {} (최소: {})", 
                balance, GasConfig.BNB_GAS_MASTER_MIN_BALANCE);
            gasRefillService.sendLowBalanceAlert("BNB", balance);
        }
    }
    
    private void checkSolMasterBalance() {
        String masterAddress = GasConfig.getEnvOrDefault(GasConfig.ENV_SOL_GAS_MASTER_ADDRESS, "");
        
        if (masterAddress.isEmpty()) {
            return;
        }
        
        // TODO: 실제 SOL 잔고 조회
        BigDecimal balance = new BigDecimal("200"); // 더미 값
        
        if (balance.compareTo(GasConfig.SOL_GAS_MASTER_MIN_BALANCE) < 0) {
            logger.warn("⚠️ SOL 마스터 지갑 잔고 부족: {} (최소: {})", 
                balance, GasConfig.SOL_GAS_MASTER_MIN_BALANCE);
            gasRefillService.sendLowBalanceAlert("SOL", balance);
        }
    }
}

