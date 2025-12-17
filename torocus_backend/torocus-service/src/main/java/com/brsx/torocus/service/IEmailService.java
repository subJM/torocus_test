package com.brsx.torocus.service;

/**
 * 이메일 인증 서비스 인터페이스
 */
public interface IEmailService {
    
    /**
     * 이메일로 인증코드 발송
     * @param email 이메일 주소
     * @return 발송 결과
     */
    Object sendEmailCode(String email);
    
    /**
     * 이메일 인증코드 검증
     * @param email 이메일 주소
     * @param code 인증코드
     * @return 검증 결과
     */
    Object validateEmailCode(String email, String code);
}


