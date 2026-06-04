package com.sentiexception.infrastructure.email.api.impl;

import com.sentiexception.infrastructure.email.api.EmailSender;
import com.sentiexception.infrastructure.email.config.EmailProperties;
import com.sentiexception.infrastructure.email.exception.EmailException;
import com.sentiexception.infrastructure.email.model.HtmlEmailMessage;
import com.sentiexception.infrastructure.email.utils.EmailAddressUtils;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.nio.charset.StandardCharsets;

@RequiredArgsConstructor
public class EmailSenderImpl implements EmailSender {

    private final JavaMailSender mailSender;
    private final EmailProperties emailProperties;

    private static final boolean DISABLE_MULTIPART_MESSAGE = false;

    private static final boolean ENABLE_HTML_CONTENT = true;

    @Override
    public void sendHtmlMessage(String to, HtmlEmailMessage message) {
        if (!EmailAddressUtils.isValid(to)) {
            throw new EmailException("收信人邮箱为空或格式不合法");
        }

        String subject = message.subject();
        String html = message.htmlContent();
        if (subject == null || subject.isBlank()) {
            throw new EmailException("邮件主题不能为空");
        }
        if (html == null || html.isBlank()) {
            throw new EmailException("邮件内容不能为空");
        }

        String normalizedTo = EmailAddressUtils.normalize(to);

        try {
            MimeMessage mailMessage = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(
                    mailMessage, DISABLE_MULTIPART_MESSAGE, StandardCharsets.UTF_8.name()
            );

            helper.setFrom(emailProperties.from());
            helper.setTo(normalizedTo);
            helper.setSubject(subject);
            helper.setText(html, ENABLE_HTML_CONTENT);

            mailSender.send(mailMessage);

        } catch (MessagingException e) {
            throw new EmailException("构建 HTML 邮件失败", e);
        } catch (MailException e) {
            throw new EmailException("发送 HTML 邮件失败", e);
        }
    }
}
