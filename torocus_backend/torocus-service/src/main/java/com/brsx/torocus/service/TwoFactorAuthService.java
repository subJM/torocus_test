package com.brsx.torocus.service;

/**
 * 2FA (Two-Factor Authentication) 서비스 인터페이스
 */
public interface TwoFactorAuthService {
    
    /**
     * 2FA Secret Key 생성
     * @param userId 사용자 ID
     * @return Base32 인코딩된 Secret Key
     */
    String generateSecretKey(Long userId);
    
    /**
     * QR 코드 URL 생성 (Google Authenticator용)
     * @param userId 사용자 ID
     * @param secretKey Secret Key
     * @return QR 코드 URL
     */
    String generateQRCodeUrl(Long userId, String secretKey);
    
    /**
     * TOTP 코드 검증
     * @param userId 사용자 ID
     * @param otpCode 사용자가 입력한 6자리 OTP 코드
     * @return 검증 성공 여부
     */
    boolean verifyOTP(Long userId, String otpCode);
    
    /**
     * 2FA 활성화
     * @param userId 사용자 ID
     * @param secretKey Secret Key
     * @return 활성화 성공 여부
     */
    boolean enable2FA(Long userId, String secretKey);
    
    /**
     * 2FA 비활성화
     * @param userId 사용자 ID
     * @return 비활성화 성공 여부
     */
    boolean disable2FA(Long userId);
}

