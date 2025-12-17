package com.brsx.torocus.service;

/**
 * 가스 잔고 모니터링 서비스 인터페이스
 */
public interface GasMonitorService {
    
    /**
     * 마스터 지갑 잔고 체크 (스케줄러: 1분마다)
     */
    void checkMasterWalletBalances();
    
    /**
     * Hot Wallet 임계값 체크
     */
    void checkHotWalletThresholds();
}

