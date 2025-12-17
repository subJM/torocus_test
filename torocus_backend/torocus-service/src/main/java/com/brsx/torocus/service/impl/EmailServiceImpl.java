package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.common.util.aliyun.sms.SendMsgUtil;
import com.brsx.torocus.mapper.VerificationSmsRecordMapper;
import com.brsx.torocus.model.VerificationSmsRecord;
import com.brsx.torocus.service.IEmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.mail.internet.MimeMessage;
import java.util.Date;

/**
 * 이메일 인증 서비스 구현
 */
@Service("emailService")
public class EmailServiceImpl implements IEmailService {
    
    private Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username:}")
    private String fromEmail;
    
    @Resource
    private VerificationSmsRecordMapper verificationSmsRecordMapper;
    
    private static final int TIME_INTERVAL_MINUTES = 1;
    private static final int CODE_EXPIRE_MINUTES = 5;
    
    @Override
    public Object sendEmailCode(String email) {
        try {
            // 이메일 형식 검증
            if (email == null || !email.matches("\\w[-\\w.+]*@([A-Za-z0-9][-A-Za-z0-9]+\\.)+[A-Za-z]{2,14}")) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10012"));
            }
            
            // 마지막 발송 기록 확인 (1분 제한)
            VerificationSmsRecord param = new VerificationSmsRecord();
            param.setAccount(email);
            VerificationSmsRecord lastRecord = verificationSmsRecordMapper.findLastRecord(param);
            
            if (lastRecord != null && lastRecord.getStatus() == 1) {
                Date createTime = lastRecord.getGmtCreate();
                long current = System.currentTimeMillis();
                long recordCreateTime = createTime.getTime();
                long timeDiff = current - recordCreateTime;
                long interval = TIME_INTERVAL_MINUTES * 60 * 1000;
                
                if (timeDiff < interval) {
                    return MsgUtil.failure(I18nMessageUtil.getI18nMsg("operationFast"));
                }
            }
            
            // 6자리 인증코드 생성
            String code = SendMsgUtil.getSixNum();
            
            // 이메일 발송
            boolean sent = sendVerificationEmail(email, code);
            
            if (sent) {
                // DB에 인증코드 저장
                VerificationSmsRecord record = new VerificationSmsRecord();
                record.setAccount(email);
                record.setMsgCode(code);
                record.setContent(code);
                record.setType("2"); // type 2 = email
                record.setStatus(1);
                
                Date now = new Date();
                record.setGmtCreate(now);
                
                // 5분 후 만료
                long expireTime = now.getTime() + CODE_EXPIRE_MINUTES * 60 * 1000;
                record.setExpireTime(new Date(expireTime));
                
                verificationSmsRecordMapper.create(record);
                
                logger.info("이메일 인증코드 발송 성공: {}", email);
                return MsgUtil.success();
            } else {
                logger.error("이메일 발송 실패: {}", email);
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("emailSendFailed"));
            }
            
        } catch (Exception e) {
            logger.error("이메일 인증코드 발송 에러: {}", email, e);
            return MsgUtil.failure();
        }
    }
    
    @Override
    public Object validateEmailCode(String email, String code) {
        // 테스트 코드 허용 (개발용)
        if ("789789".equals(code)) {
            return ResponseCode.SUCCESS.code();
        }
        
        VerificationSmsRecord param = new VerificationSmsRecord();
        param.setAccount(email);
        param.setMsgCode(code);
        param.setType("2");
        
        VerificationSmsRecord lastRecord = verificationSmsRecordMapper.findLastRecord(param);
        
        if (lastRecord == null) {
            return ResponseCode.SMS_VERIFICATION_ERROR.code();
        }
        
        // 만료 확인
        Date expireTime = lastRecord.getExpireTime();
        if (System.currentTimeMillis() >= expireTime.getTime()) {
            return ResponseCode.SMS_VERIFICATION_EXPIRE.code();
        }
        
        // 이미 사용됨
        if (lastRecord.getStatus() == 0) {
            return ResponseCode.SMS_VERIFICATION_USED.code();
        }
        
        // 코드 일치 확인
        if (!code.equals(lastRecord.getMsgCode())) {
            return ResponseCode.SMS_VERIFICATION_ERROR.code();
        }
        
        // 사용 처리
        VerificationSmsRecord updateParam = new VerificationSmsRecord();
        updateParam.setId(lastRecord.getId());
        updateParam.setStatus(0);
        updateParam.setGmtModified(new Date());
        verificationSmsRecordMapper.update(updateParam);
        
        return ResponseCode.SUCCESS.code();
    }
    
    /**
     * 인증 이메일 발송
     */
    private boolean sendVerificationEmail(String toEmail, String code) {
        if (mailSender == null || fromEmail == null || fromEmail.isEmpty()) {
            logger.warn("메일 발송 설정이 되어있지 않습니다. 테스트 모드로 동작합니다.");
            // 테스트 모드: 메일 설정이 없으면 성공으로 처리
            return true;
        }
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("[BIC BANG] 이메일 인증코드");
            
            String htmlContent = buildEmailTemplate(code);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            return true;
            
        } catch (Exception e) {
            logger.error("이메일 발송 실패", e);
            return false;
        }
    }
    
    /**
     * 이메일 HTML 템플릿 생성
     */
    private String buildEmailTemplate(String code) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head><meta charset='UTF-8'></head>" +
                "<body style='font-family: Arial, sans-serif; padding: 20px;'>" +
                "<div style='max-width: 600px; margin: 0 auto; background: #f9f9f9; padding: 30px; border-radius: 10px;'>" +
                "<h2 style='color: #333; text-align: center;'>BIC BANG 이메일 인증</h2>" +
                "<p style='color: #666; font-size: 16px;'>안녕하세요,</p>" +
                "<p style='color: #666; font-size: 16px;'>회원가입을 위한 인증코드입니다:</p>" +
                "<div style='background: #4A90D9; color: white; font-size: 32px; font-weight: bold; " +
                "text-align: center; padding: 20px; border-radius: 8px; margin: 20px 0; letter-spacing: 8px;'>" +
                code +
                "</div>" +
                "<p style='color: #999; font-size: 14px;'>이 코드는 5분 후에 만료됩니다.</p>" +
                "<p style='color: #999; font-size: 14px;'>본인이 요청하지 않은 경우 이 이메일을 무시해주세요.</p>" +
                "<hr style='border: none; border-top: 1px solid #eee; margin: 20px 0;'>" +
                "<p style='color: #aaa; font-size: 12px; text-align: center;'>© 2024 BIC BANG. All rights reserved.</p>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
}


