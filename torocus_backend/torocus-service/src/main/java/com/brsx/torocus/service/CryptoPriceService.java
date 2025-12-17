package com.brsx.torocus.service;

import java.util.Map;

public interface CryptoPriceService {
    /**
     * 실시간 암호화폐 가격 정보 조회
     * @return Map<coinId, Map<"usd", "usd_24h_change">>
     */
    Map<String, Map<String, Double>> getCryptoPrices();
    
    /**
     * 가격 정보 강제 업데이트
     */
    void updatePrices();
    
    /**
     * 차트 데이터 조회
     * @param coinId 코인 ID (bitcoin, ethereum, etc.)
     * @param days 일수 (1, 7, 30, 90, 365)
     * @return JSON 문자열
     */
    String getChartData(String coinId, String days);
}

