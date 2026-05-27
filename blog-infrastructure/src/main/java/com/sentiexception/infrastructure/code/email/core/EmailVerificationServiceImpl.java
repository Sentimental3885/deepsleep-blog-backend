package com.sentiexception.infrastructure.code.email.core;

import com.sentiexception.infrastructure.code.email.api.EmailCodeScene;
import com.sentiexception.infrastructure.code.email.api.EmailVerificationService;
import com.sentiexception.infrastructure.code.store.CodeStore;
import com.sentiexception.infrastructure.email.api.EmailSender;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private final EmailSender emailSender;
    private final CodeStore codeStore;

    @Override
    public void sendEmailCode(EmailCodeScene scene, String email) {

    }

    @Override
    public void checkSmsCode(EmailCodeScene scene, String email, String code) {

    }
}
