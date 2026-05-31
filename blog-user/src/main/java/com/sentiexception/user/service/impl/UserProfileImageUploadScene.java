package com.sentiexception.user.service.impl;

import com.sentiexception.infrastructure.file.image.ImageUploadScene;
import lombok.RequiredArgsConstructor;
import org.springframework.util.unit.DataSize;

@RequiredArgsConstructor
public enum UserProfileImageUploadScene implements ImageUploadScene {

    AVATAR("avatars", DataSize.ofMegabytes(5)),
    BACKGROUND("backgrounds", DataSize.ofMegabytes(10))
    ;

    private final String sceneName;
    private final DataSize maxImageSize;

    @Override
    public String sceneName() {
        return sceneName;
    }

    @Override
    public DataSize maxImageSize() {
        return maxImageSize;
    }
}
