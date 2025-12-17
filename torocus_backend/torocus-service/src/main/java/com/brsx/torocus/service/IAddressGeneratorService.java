package com.brsx.torocus.service;

/**
 * 주소 생성 서비스 인터페이스
 * 모든 코인 주소 생성 및 데이터베이스 저장 담당
 */
public interface IAddressGeneratorService {
    
    /**
     * 특정 코인 주소 생성 및 저장
     * @param uid 사용자 ID
     * @param coinType 코인 타입 (BTC, ETH, TRX, BNB, SOL, USDT_ERC20, USDT_TRC20)
     * @return 생성된 주소
     */
    String generateAndSaveAddress(Long uid, String coinType);
    
    /**
     * 모든 코인 주소 일괄 생성 및 저장
     * @param uid 사용자 ID
     * @return 성공 여부
     */
    boolean generateAllAddresses(Long uid);
    
    /**
     * 주소가 없을 때 자동 생성
     * @param uid 사용자 ID
     * @param coinType 코인 타입
     * @return 생성된 주소 또는 기존 주소
     */
    String getOrGenerateAddress(Long uid, String coinType);
    
    /**
     * 기존 유저들의 주소 마이그레이션 (배치 작업용)
     * DepositAddressMapping에 주소가 없는 유저들에게 개별 주소 생성
     * @param limit 한 번에 처리할 최대 유저 수 (null이면 모든 유저)
     * @return 마이그레이션된 유저 수
     */
    int migrateExistingUserAddresses(Integer limit);
}



