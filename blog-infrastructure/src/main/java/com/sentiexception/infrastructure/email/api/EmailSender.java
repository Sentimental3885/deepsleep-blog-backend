package com.sentiexception.infrastructure.email.api;

import com.sentiexception.infrastructure.email.model.HtmlEmailMessage;

public interface EmailSender {

    void sendHtmlMessage(String to, HtmlEmailMessage message);
}
