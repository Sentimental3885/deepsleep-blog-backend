package com.sentiexception.infrastructure.code.email.model;

import com.sentiexception.infrastructure.email.config.EmailProperties;

import java.time.Year;

public record RegisterEmailTemplateModel(
        String brandName,
        String siteDomain,
        String horizontalLogoUrl,

        String homeUrl,
        String supportUrl,
        String aboutUrl,
        String privacyUrl,
        String termsUrl,

        String recipientEmail,
        String verificationCode,
        Integer expireMinutes,
        String operationTime,

        Integer copyrightYear
) {

    public static RegisterEmailTemplateModel of(
            EmailProperties emailProperties,
            String recipientEmail,
            String verificationCode,
            Integer expireMinutes,
            String operationTime
    ) {
        return new RegisterEmailTemplateModel(
                emailProperties.brandName(),
                emailProperties.siteDomain(),
                emailProperties.horizontalLogoUrl(),
                emailProperties.homeUrl(),
                emailProperties.supportUrl(),
                emailProperties.aboutUrl(),
                emailProperties.privacyUrl(),
                emailProperties.termsUrl(),
                recipientEmail,
                verificationCode,
                expireMinutes,
                operationTime,
                Year.now().getValue()
        );
    }
}