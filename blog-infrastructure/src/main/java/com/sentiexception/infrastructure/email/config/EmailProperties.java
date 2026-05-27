package com.sentiexception.infrastructure.email.config;

import lombok.NonNull;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("blog.email")
public record EmailProperties (
        @NonNull
        String brandName,
        @NonNull
        String siteDomain,
        @NonNull
        String horizontalLogoUrl,

        @NonNull
        String homeUrl,
        String supportUrl,
        String aboutUrl,
        String privacyUrl,
        String termsUrl,
        @NonNull
        String from
) {
    private static final String EXAMPLE_SITE = "https://example.com";

    public EmailProperties {
        if (supportUrl == null) supportUrl = EXAMPLE_SITE;
        if (aboutUrl == null) aboutUrl = EXAMPLE_SITE;
        if (privacyUrl == null) privacyUrl = EXAMPLE_SITE;
        if (termsUrl == null) termsUrl = "https://example.com";
    }
}
