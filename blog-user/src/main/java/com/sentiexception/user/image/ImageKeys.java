package com.sentiexception.user.image;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@Getter
@RequiredArgsConstructor
public enum ImageKeys {

    AVATAR("avatars"),
    BACKGROUND("backgrounds"),
    ;

    /**
     * OSS Keys 标准分隔符
     */
    private static final String SEP = "/";

    /**
     * 点
     */
    private static final String DOT = ".";

    /**
     * 生成OSS key，格式：{bizName}/{userId}/{yyyyMMdd}/{uuid}.{ext}
     * @param userId 用户 id
     * @param imageType 文件类型
     */
    public String build(Long userId, LegalImageType imageType) {

        LocalDate d = LocalDate.now();
        String datePath = String.format("%s%04d%02d%02d%s",
                SEP, d.getYear(), d.getMonthValue(), d.getDayOfMonth(), SEP);

        return bizName + SEP + userId + datePath + java.util.UUID.randomUUID() + DOT + imageType.getExtension();
    }

    private final String bizName;
}
