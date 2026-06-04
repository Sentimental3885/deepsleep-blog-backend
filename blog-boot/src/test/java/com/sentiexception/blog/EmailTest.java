package com.sentiexception.blog;

import com.sentiexception.BlogBootApplication;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Date;

@SpringBootTest(classes = BlogBootApplication.class)
public class EmailTest {

    private static final String FROM_ADDR =  String.format("DeepSleep Blog <%s>", "noreply@mail.sentiexception.com");

    private static final String TO_ADDR = "CarolineFloyd3885@gmail.com";

    private static final Logger log = LoggerFactory.getLogger(EmailTest.class);

    @Resource
    private JavaMailSender mailSender;

    @Test
    public void emailSend() {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(FROM_ADDR);
        mailMessage.setTo(TO_ADDR);
        mailMessage.setSentDate(new Date());
        mailMessage.setSubject("这是一封测试邮件");
        mailMessage.setText("你好，这是您订阅的测试邮件\n请注意，本邮件不需要回复");

        try {
            mailSender.send(mailMessage);
        } catch (MailSendException e) {
            log.error("邮件发送失败，失败消息数量={}", e.getFailedMessages().size(), e);

            for (Exception ex : e.getMessageExceptions()) {
                log.error("底层邮件异常: {}", ex.getMessage(), ex);
            }

            throw new RuntimeException("邮件发送失败", e);
        } catch (MailAuthenticationException e) {
            log.error("SMTP 认证失败，请检查发信地址和 SMTP 密码", e);
            throw new RuntimeException("SMTP 认证失败", e);
        } catch (MailException e) {
            log.error("邮件发送异常", e);
            throw new RuntimeException("邮件发送异常", e);
        }
    }
}
