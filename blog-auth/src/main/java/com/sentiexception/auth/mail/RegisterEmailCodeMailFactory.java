package com.sentiexception.auth.mail;

import com.sentiexception.infrastructure.email.api.EmailTemplateRenderer;
import com.sentiexception.infrastructure.email.config.EmailProperties;
import com.sentiexception.infrastructure.email.model.HtmlEmailMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
@RequiredArgsConstructor
public class RegisterEmailCodeMailFactory {

    private final EmailProperties emailProperties;
    private final EmailTemplateRenderer renderer;

    private static final String REGISTER_EMAIL_TEMPLATE_NAME = "register-code-email";
    private static final String REGISTER_EMAIL_SUBJECT = "DeepSleep博客 注册验证码";

    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public HtmlEmailMessage create(String recipientEmail, String code, Integer expireMinutes, LocalDateTime operationTime) {
        RegisterEmailTemplateModel model = RegisterEmailTemplateModel.of(
                emailProperties,
                recipientEmail,
                code,
                expireMinutes,
                operationTime.format(dtf)
        );

        String html = renderer.render(REGISTER_EMAIL_TEMPLATE_NAME, model);
        return new HtmlEmailMessage(REGISTER_EMAIL_SUBJECT, html);
    }
}
