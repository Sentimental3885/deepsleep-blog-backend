package com.sentiexception.blog;

import com.sentiexception.BlogBootApplication;
import com.sentiexception.auth.mail.RegisterEmailCodeMailFactory;
import com.sentiexception.infrastructure.code.email.EmailVerificationService;
import com.sentiexception.infrastructure.code.exception.VerificationCodeErrorCode;
import com.sentiexception.infrastructure.code.exception.VerificationException;
import com.sentiexception.infrastructure.code.sms.SmsVerificationService;
import com.sentiexception.infrastructure.code.store.CodeScene;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

@SpringBootTest(classes = BlogBootApplication.class)
public class CodeTest {

    private static final Logger log = LoggerFactory.getLogger(CodeTest.class);

    @Resource
    private SmsVerificationService smsVerificationService;

    private static final String testPhone = "18562611095";

    enum TestCodeScene implements CodeScene {
        SMS_TEST("test", Channel.sms),
        EMAIL_TEST("test", Channel.email),
        ;

        private final String sceneName;
        private final Channel channel;

        TestCodeScene(String sceneName, Channel channel) {
            this.sceneName = sceneName;
            this.channel = channel;
        }

        @Override
        public String channel() {
            return channel.name();
        }

        @Override
        public String sceneName() {
            return sceneName;
        }

    }

    @Test
    public void smsSendTest() {
        smsVerificationService.sendSmsCode(TestCodeScene.SMS_TEST, testPhone);
    }

    @Test
    public void smsCheckTest() {
        try{
            smsVerificationService.checkSmsCode(TestCodeScene.SMS_TEST, testPhone, "5841364");
        } catch (VerificationException e) {
            if (e.getErrorCode() == VerificationCodeErrorCode.CODE_INCORRECT) {
                log.error("对了");
            } else if (e.getErrorCode() == VerificationCodeErrorCode.FAILED_ATTEMPTS_TOO_MUCH) {
                log.error("超了");
            }
            log.error("e: msg={}", e.getErrorCode().getMsg(), e);
        }

    }

    @Resource
    public EmailVerificationService emailVerificationService;

    @Resource
    public RegisterEmailCodeMailFactory registerEmailCodeMailFactory;

    private static final String testEmail = "CarolineFloyd3885@gmail.com";

    @Test
    public void registerEmailCodeSendTest() {
        emailVerificationService.sendVerificationEmail(
                TestCodeScene.EMAIL_TEST,
                testEmail,
                (code, expireMinutes) -> registerEmailCodeMailFactory.create(
                        testEmail, code, expireMinutes, LocalDateTime.now()
                )
        );
    }

    @Test
    public void registerEmailCheckTest() {
        try{
            emailVerificationService.checkEmailCode(TestCodeScene.EMAIL_TEST, testEmail, "355287");
        } catch (VerificationException e) {
            if (e.getErrorCode() == VerificationCodeErrorCode.CODE_INCORRECT) {
                log.error("对了");
            } else if (e.getErrorCode() == VerificationCodeErrorCode.FAILED_ATTEMPTS_TOO_MUCH) {
                log.error("超了");
            }
            log.error("e: msg={}", e.getErrorCode().getMsg(), e);
        }

    }
}
