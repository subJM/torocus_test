package com.brsx.torocus.service;

import com.brsx.torocus.model.HotWallet;

import java.math.BigDecimal;
import java.util.List;

/**
 * Hot Wallet 관리 서비스
 */
public interface IHotWalletService {

    /**
     * 코인 타입 기준 Hot Wallet 조회 (캐시 사용)
     */
    HotWallet getByCoinType(String coinType);

    /**
     * Hot Wallet 주소 반환 (없으면 null)
     */
    String getHotWalletAddress(String coinType);

    /**
     * AES 복호화된 프라이빗 키 반환
     */
    String getHotWalletPrivateKey(String coinType);

    /**
     * 환경 변수 기반 기본값으로 Hot Wallet 데이터를 초기화/갱신
     */
    HotWallet ensureHotWallet(String coinType);

    /**
     * 전체 목록
     */
    List<HotWallet> listAll();

    /**
     * 캐시 새로고침
     */
    void refreshCache();

    /**
     * Hot Wallet 온체인 잔액 갱신
     */
    void updateBalance(String coinType, BigDecimal balance);
}

