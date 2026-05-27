package com.sentiexception.infrastructure.email.api.impl;

import com.sentiexception.infrastructure.email.api.EmailSender;
import com.sentiexception.infrastructure.email.config.EmailProperties;
import com.sentiexception.infrastructure.email.exception.EmailException;
import com.sentiexception.infrastructure.email.utils.EmailAddressUtils;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class EmailSenderImpl implements EmailSender {

    private final JavaMailSender mailSender;
    private final EmailProperties emailProperties;

    private static final boolean DISABLE_MULTIPART_MESSAGE = false;

    private static final boolean ENABLE_HTML_CONTENT = true;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^(?=.{1,254}$)" +
                    "(?=.{1,64}@)" +
                    "[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+" +
                    "(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*" +
                    "@" +
                    "(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+" +
                    "[A-Za-z]{2,63}$"
    );

    @Override
    public void sendHtmlMessage(String to, String subject, String html) {
        if (!EmailAddressUtils.isValid(to)) {
            throw new EmailException("收信人邮箱为空或格式不合法");
        }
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
