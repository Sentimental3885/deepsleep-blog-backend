package com.sentiexception.infrastructure.email.model;

public record HtmlEmailMessage(
        String subject,
        String htmlContent
) {
}
