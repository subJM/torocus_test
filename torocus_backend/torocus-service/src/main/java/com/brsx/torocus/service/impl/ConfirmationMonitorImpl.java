package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.constant.GasConfig;
import com.brsx.torocus.mapper.WithdrawalTransactionMapper;
import com.brsx.torocus.service.WithdrawalRebateService;
import com.brsx.torocus.model.WithdrawalTransaction;
import com.brsx.torocus.service.ConfirmationMonitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 트랜잭션 컨펌 모니터링 서비스 구현
 */
@Service
public class ConfirmationMonitorImpl implements ConfirmationMonitor {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfirmationMonitorImpl.class);
    
    @Resource
    private WithdrawalTransactionMapper withdrawalTransactionMapper;
    @Resource
    private WithdrawalRebateService withdrawalRebateService;
    
    /**
     * 출금 트랜잭션 컨펌 업데이트 (30초마다)
     */
    @Override
    @Scheduled(fixedDelay = 30000) // 30초
    public void updateWithdrawalConfirmations() {
        try {
            // 1. confirming 상태의 트랜잭션 조회
            List<WithdrawalTransaction> txList = withdrawalTransactionMapper.selectByStatus("confirming");
            
            if (txList.isEmpty()) {
                return;
            }
            
            logger.debug("📡 컨펌 추적 중인 트랜잭션: {} 건", txList.size());
            
            for (WithdrawalTransaction tx : txList) {
                try {
                    // 2. 블록체인별 컨펌 수 조회
                    int currentConfirmations = getConfirmations(tx.getTxHash(), tx.getCoinType());
                    
                    // 3. 컨펌 수 업데이트
                    tx.setConfirmations(currentConfirmations);
                    
                    // 4. 필요 컨펌 수 도달 시 confirmed 상태로 변경
                    if (currentConfirmations >= tx.getRequiredConfirmations()) {
                        tx.setStatus("confirmed");
                        tx.setConfirmedAt(new Date());
                        logger.info("✅ 출금 완료 ({}회 컨펌) - TxHash: {}", 
                            currentConfirmations, tx.getTxHash());
                        
                        // TODO: 사용자 푸시 알림
                        // pushService.sendWithdrawalConfirmed(tx.getUserId(), tx);
                        try {
                            withdrawalRebateService.distributeWithdrawalFeeRebate(tx.getId());
                        } catch (Exception e) {
                            logger.error("출금 리베이트 분배 실패 (TxId: {}): {}", tx.getId(), e.getMessage());
                        }
                    }
                    
                    withdrawalTransactionMapper.updateByPrimaryKey(tx);
                    
                } catch (Exception e) {
                    logger.error("트랜잭션 컨펌 업데이트 실패 (TxHash: {}): {}", 
                        tx.getTxHash(), e.getMessage());
                }
            }
        } catch (Exception e) {
            logger.error("컨펌 모니터링 오류: " + e.getMessage(), e);
        }
    }
    
    /**
     * 블록체인별 컨펌 수 조회 (시뮬레이션)
     */
    private int getConfirmations(String txHash, String coinType) {
        // TODO: 실제 블록체인 RPC 호출
        // - TRX: TronGrid API
        // - ETH: Web3j getTransactionReceipt
        // - BNB: Web3j getTransactionReceipt
        // - SOL: Solana RPC getConfirmedTransaction
        // - BTC: Bitcoin RPC getrawtransaction
        
        // 시뮬레이션: 랜덤 컨펌 수 반환
        int simulatedConfirmations = (int) (Math.random() * 20);
        
        logger.debug("컨펌 조회 (시뮬레이션) - {} {}: {} confirmations", 
            coinType, txHash, simulatedConfirmations);
        
        return simulatedConfirmations;
    }
}

