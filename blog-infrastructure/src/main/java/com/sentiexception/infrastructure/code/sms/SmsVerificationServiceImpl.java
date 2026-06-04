package com.sentiexception.infrastructure.code.sms;

import com.sentiexception.infrastructure.code.store.CodeStore;
import com.sentiexception.infrastructure.code.store.CodeScene;
import com.sentiexception.infrastructure.code.utils.VerificationCodeRandomGenerator;
import com.sentiexception.infrastructure.sms.SmsSender;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SmsVerificationServiceImpl implements SmsVerificationService{

    private final SmsSender smsSender;
    private final VerificationCodeRandomGenerator randomGenerator;
    private final CodeStore codeStore;


    @Override
    public void sendSmsCode(CodeScene scene, String phone) {
        codeStore.setIntervalLock(scene, phone);

        String code = randomGenerator.generateCode();
        codeStore.codeStorage(scene, phone, code);
        try {
            smsSender.send(phone, code);
        } catch (RuntimeException e) {
            codeStore.releaseIntervalLock(scene, phone);
            codeStore.codeDelete(scene, phone);
            throw e;
        }
    }

    @Override
    public void checkSmsCode(CodeScene scene, String phone, String code) {
        codeStore.codeVerify(scene, phone, code);
    }
}
