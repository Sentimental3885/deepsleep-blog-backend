package com.sentiexception.blog;

import com.sentiexception.BlogBootApplication;
import com.sentiexception.infrastructure.sms.api.SmsVerificationService;
import com.sentiexception.infrastructure.sms.exception.SmsErrorCode;
import com.sentiexception.infrastructure.sms.exception.SmsVerificationException;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = BlogBootApplication.class)
public class SmsTest {

    private static final Logger log = LoggerFactory.getLogger(SmsTest.class);

    @Resource
    private SmsVerificationService smsService;

    private static final String testPhone = "18511451419";

    @Test
    public void smsSendTest() {
        smsService.sendSmsCode(() -> "test", testPhone);
    }

    @Test
    public void smsCheckTest() {
        try{
            String token = smsService.checkSmsCode(() -> "test", testPhone, "655945");
            System.out.println(token);
        } catch (SmsVerificationException e) {
            if (e.getSmsErrorCode() == SmsErrorCode.CODE_INCORRECT) {
                log.error("对了");
            } else if (e.getSmsErrorCode() == SmsErrorCode.FAILED_ATTEMPTS_TOO_MUCH) {
                log.error("超了");
            }
            log.error("e: ", e);
        }
    }

    @Test
    public void smsTokenConsumeTest() {
        String token = "d3T1-BeziHvLVaZQBjIpQEv04lisI68tUn4m7RDPVm8";
        try {
            smsService.consumeToken(() -> "test", token);
            log.info("验证成功！！！！！");
        } catch (SmsVerificationException e) {
            if (e.getSmsErrorCode() == SmsErrorCode.INVALID_TOKEN) {
                log.error("对了");
            }
            log.error("e:", e);
        }
    }

}
