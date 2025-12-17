package com.brsx.torocus.service.impl;

import com.brsx.torocus.mapper.SysUserMapper;
import com.brsx.torocus.model.SysUser;
import com.brsx.torocus.service.TwoFactorAuthService;
import org.apache.commons.codec.binary.Base32;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;

/**
 * 2FA (TOTP) 서비스 구현
 */
@Service
public class TwoFactorAuthServiceImpl implements TwoFactorAuthService {
    
    private static final Logger logger = LoggerFactory.getLogger(TwoFactorAuthServiceImpl.class);
    
    @Resource
    private SysUserMapper sysUserMapper;
    
    private static final String ISSUER = "BIC_BANG"; // 앱 이름
    private static final int TIME_STEP = 30; // 30초 단위
    private static final int CODE_DIGITS = 6; // 6자리 코드
    
    @Override
    public String generateSecretKey(Long userId) {
        // Base32 인코딩된 랜덤 Secret Key 생성
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[20]; // 160 bits
        random.nextBytes(bytes);
        
        Base32 base32 = new Base32();
        String secretKey = base32.encodeToString(bytes);
        
        logger.info("2FA Secret Key 생성 완료 - 사용자: {}", userId);
        return secretKey;
    }
    
    @Override
    public String generateQRCodeUrl(Long userId, String secretKey) {
        // Google Authenticator QR 코드 URL 생성
        // otpauth://totp/BIC_BANG:user@example.com?secret=JBSWY3DPEHPK3PXP&issuer=BIC_BANG
        
        SysUser user = sysUserMapper.selectById(String.valueOf(userId));
        String account = user != null ? user.getAccount() : "user" + userId;
        
        String qrUrl = String.format(
            "otpauth://totp/%s:%s?secret=%s&issuer=%s",
            ISSUER,
            account,
            secretKey,
            ISSUER
        );
        
        logger.info("QR 코드 URL 생성 완료 - 사용자: {}", userId);
        return qrUrl;
    }
    
    @Override
    public boolean verifyOTP(Long userId, String otpCode) {
        try {
            SysUser user = sysUserMapper.selectById(String.valueOf(userId));
            
            if (user == null || user.getTwoFactorSecret() == null) {
                logger.warn("2FA 설정되지 않음 - 사용자: {}", userId);
                return false;
            }
            
            String secretKey = user.getTwoFactorSecret();
            
            // 현재 시간 기준 TOTP 코드 생성
            long currentTime = Instant.now().getEpochSecond() / TIME_STEP;
            
            // ±1 time window 검증 (시간 오차 허용)
            for (int i = -1; i <= 1; i++) {
                String generatedCode = generateTOTP(secretKey, currentTime + i);
                if (generatedCode.equals(otpCode)) {
                    logger.info("2FA 검증 성공 - 사용자: {}", userId);
                    return true;
                }
            }
            
            logger.warn("2FA 검증 실패 - 사용자: {}, 입력 코드: {}", userId, otpCode);
            return false;
            
        } catch (Exception e) {
            logger.error("2FA 검증 오류 - 사용자: {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean enable2FA(Long userId, String secretKey) {
        try {
            SysUser user = sysUserMapper.selectById(String.valueOf(userId));
            if (user == null) {
                return false;
            }
            
            user.setTwoFactorSecret(secretKey);
            user.setTwoFactorEnabled(1);
            
            int result = sysUserMapper.update(user);
            
            if (result > 0) {
                logger.info("2FA 활성화 완료 - 사용자: {}", userId);
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("2FA 활성화 실패 - 사용자: {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean disable2FA(Long userId) {
        try {
            SysUser user = sysUserMapper.selectById(String.valueOf(userId));
            if (user == null) {
                return false;
            }
            
            user.setTwoFactorSecret(null);
            user.setTwoFactorEnabled(0);
            
            int result = sysUserMapper.update(user);
            
            if (result > 0) {
                logger.info("2FA 비활성화 완료 - 사용자: {}", userId);
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("2FA 비활성화 실패 - 사용자: {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * TOTP 코드 생성
     */
    private String generateTOTP(String secretKey, long timeCounter) throws NoSuchAlgorithmException, InvalidKeyException {
        Base32 base32 = new Base32();
        byte[] decodedKey = base32.decode(secretKey);
        
        // HMAC-SHA1 계산
        byte[] data = ByteBuffer.allocate(8).putLong(timeCounter).array();
        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec(decodedKey, "HmacSHA1"));
        byte[] hash = mac.doFinal(data);
        
        // Dynamic Truncation
        int offset = hash[hash.length - 1] & 0x0F;
        int binary = ((hash[offset] & 0x7F) << 24)
            | ((hash[offset + 1] & 0xFF) << 16)
            | ((hash[offset + 2] & 0xFF) << 8)
            | (hash[offset + 3] & 0xFF);
        
        int otp = binary % (int) Math.pow(10, CODE_DIGITS);
        
        // 6자리로 포맷팅
        return String.format("%0" + CODE_DIGITS + "d", otp);
    }
}

