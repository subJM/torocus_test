package com.torocus23.network;

public class BaseUrl {
    // ========================================
    // 환경 설정 (배포 시 IS_PRODUCTION = true로 변경)
    // ========================================
    private static final boolean IS_PRODUCTION = true;  // ✅ 프로덕션 모드: 서버 배포용
    
    // ----------------------------------------
    // 개발 환경 URL (로컬/테스트)
    // ----------------------------------------
    private static final String DEV_BASE_URL = "http://10.0.2.2:9001/";
    private static final String DEV_WS_URL = "ws://10.0.2.2:9001/";
    private static final String DEV_IMAGE_URL = "http://10.0.2.2:8060";
    
    // ----------------------------------------
    // 프로덕션 환경 URL (실제 도메인으로 변경 필수!)
    // ----------------------------------------
    private static final String PROD_BASE_URL = "http://13.213.54.140:9000/";
    private static final String PROD_WS_URL = "ws://13.213.54.140:9000/";
    private static final String PROD_IMAGE_URL = "http://13.213.54.140:9000";
    
    // ----------------------------------------
    // 자동 선택 (수정 불필요)
    // ----------------------------------------
    public static final String url = IS_PRODUCTION ? PROD_BASE_URL : DEV_BASE_URL;
    public static final String webSocketUrl = IS_PRODUCTION ? PROD_WS_URL : DEV_WS_URL;
    public static final String imageUrl = IS_PRODUCTION ? PROD_IMAGE_URL : DEV_IMAGE_URL;
    
    // 외부 API (변경 불필요)
    public static final String url_k01 = "https://toroapi.nex2net.com/";
    public static final String url_k02 = "http://api.torosuddar.kesmai-game.com/";
}
