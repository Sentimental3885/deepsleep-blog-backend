package com.sentiexception.infrastructure.email.api;

public interface EmailSender {

    void sendHtmlMessage(String to, String subject, String html);
}
