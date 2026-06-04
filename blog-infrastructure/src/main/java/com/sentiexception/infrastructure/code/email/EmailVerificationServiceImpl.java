package com.sentiexception.infrastructure.code.email;

import com.sentiexception.infrastructure.code.config.CodeProperties;
import com.sentiexception.infrastructure.code.store.CodeStore;
import com.sentiexception.infrastructure.code.store.CodeScene;
import com.sentiexception.infrastructure.code.utils.VerificationCodeRandomGenerator;
import com.sentiexception.infrastructure.email.api.EmailSender;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private final EmailSender emailSender;
    private final VerificationCodeRandomGenerator randomGenerator;
    private final CodeStore codeStore;
    private final CodeProperties codeProperties;

    @Override
    public void sendVerificationEmail(CodeScene scene, String email, EmailCodeMessageFactory messageFactory) {
        codeStore.setIntervalLock(scene, email);

        String code = randomGenerator.generateCode();
        codeStore.codeStorage(scene, email, code);

        try {
            Integer expireMinutes = Math.toIntExact(codeProperties.codeExpireSeconds() / 60);
            emailSender.sendHtmlMessage(
                    email, messageFactory.create(code, expireMinutes)
            );
        } catch (RuntimeException e) {
            codeStore.releaseIntervalLock(scene, email);
            codeStore.codeDelete(scene, email);
            throw e;
        }
    }

    @Override
    public void checkEmailCode(CodeScene scene, String email, String code) {
        codeStore.codeVerify(scene, email, code);
    }
}
