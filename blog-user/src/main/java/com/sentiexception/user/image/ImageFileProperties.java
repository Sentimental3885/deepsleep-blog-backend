package com.sentiexception.user.image;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

@ConfigurationProperties("file.image")
public record ImageFileProperties(
        DataSize maxImageSize
) {
    private static final DataSize DEFAULT_MAX_IMAGE_SIZE = DataSize.ofMegabytes(5);

    public ImageFileProperties {
        if (maxImageSize == null) {
            maxImageSize = DEFAULT_MAX_IMAGE_SIZE;
        }
    }
}
