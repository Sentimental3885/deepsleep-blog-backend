package com.sentiexception.infrastructure.code.email.core;

import com.sentiexception.infrastructure.code.email.model.RegisterEmailTemplateModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class EmailTemplateRenderer {

    private final SpringTemplateEngine templateEngine;

    private static final String REGISTER_EMAIL_TEMPLATE = "mail/register-code-email";

    public String renderRegisterEmail(RegisterEmailTemplateModel model) {
        Context context = new Context(Locale.SIMPLIFIED_CHINESE);
        context.setVariable("model", model);

        return templateEngine.process(REGISTER_EMAIL_TEMPLATE, context);
    }
}
