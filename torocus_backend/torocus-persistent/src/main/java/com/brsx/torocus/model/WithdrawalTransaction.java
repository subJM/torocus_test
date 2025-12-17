package com.brsx.torocus.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 출금 트랜잭션 모델
 */
@Data
public class WithdrawalTransaction {
    private Long id;
    private Long userId;
    private String coinType;
    private BigDecimal amount; // 출금 금액
    private BigDecimal fee; // 수수료
    private BigDecimal netAmount; // 실제 수령 금액 (amount - fee)
    private String fromAddress; // 출금 주소 (플랫폼 Hot Wallet)
    private String toAddress; // 입금 주소 (사용자 외부 지갑)
    private String txHash; // 블록체인 트랜잭션 해시
    private String status; // pending, processing, confirming, confirmed, failed
    private Integer confirmations; // 현재 컨펌 수
    private Integer requiredConfirmations; // 필요한 컨펌 수
    private String errorMessage; // 실패 사유
    private Date createdAt; // 출금 요청 시각
    private Date confirmedAt; // 최종 컨펌 완료 시각
    
    // 어드민 승인/거절 필드
    private Long adminApprovedBy; // 승인한 관리자 ID
    private Date approvedAt; // 승인 시각
    private Long rejectedBy; // 거절한 관리자 ID
    private Date rejectedAt; // 거절 시각
    private String rejectionReason; // 거절 사유
}
