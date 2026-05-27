package com.sentiexception.infrastructure.sms.core;

import com.sentiexception.infrastructure.code.utils.VerificationCodeRandomGenerator;
import com.sentiexception.infrastructure.sms.api.SmsScene;
import com.sentiexception.infrastructure.sms.api.SmsVerificationService;
import com.sentiexception.infrastructure.sms.exception.SmsProviderException;
import com.sentiexception.infrastructure.sms.redis.SmsRedisOperator;
import com.sentiexception.infrastructure.sms.sender.SmsSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class SmsVerificationServiceImpl implements SmsVerificationService {

    private final SmsSender smsSender;
    private final VerificationCodeRandomGenerator random;
    private final SmsRedisOperator smsRedisOperator;

    @Override
    public void sendSmsCode(SmsScene scene, String phone) {
        smsRedisOperator.setIntervalLock(scene, phone);

        String code = random.generateCode();
        smsRedisOperator.smsCodeStorage(scene, phone, code);
        try {
            smsSender.send(phone, code);
        } catch (SmsProviderException e) {
            smsRedisOperator.releaseIntervalLock(scene, phone);
            throw e;
        }
    }

    @Override
    public String checkSmsCode(SmsScene scene, String phone, String code) {
        smsRedisOperator.smsCodeVerify(scene, phone, code);

        String token = random.generateToken();
        smsRedisOperator.setToken(scene, phone, token);

        return token;
    }

    @Override
    public String consumeToken(SmsScene scene, String token) {
        return smsRedisOperator.consumeToken(scene, token);
    }
}
