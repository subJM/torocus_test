package com.brsx.torocus.service;

/**
 * 트랜잭션 컨펌 모니터링 서비스 인터페이스
 */
public interface ConfirmationMonitor {
    
    /**
     * 출금 트랜잭션 컨펌 업데이트 (30초마다)
     */
    void updateWithdrawalConfirmations();
}

