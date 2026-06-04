package com.sentiexception.blog;

import com.sentiexception.BlogBootApplication;
import com.sentiexception.infrastructure.file.model.UploadFile;
import com.sentiexception.infrastructure.file.storage.FileStorage;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;

@SpringBootTest(classes = BlogBootApplication.class)
public class DefaultFileUploadTest {

    @Resource
    private FileStorage fileStorage;


    File defaultAvatar = new File("D:\\resources\\default.jpg");
    String defaultAvatarKey = "avatars/default.jpg";

    File defaultCover = new File("D:\\resources\\hushui.jpg");
    String defaultCoverKey = "covers/default.jpg";

    File defaultBackgroundImage = new File("D:\\resources\\bj.jpg");
    String defaultBackgroundImageKey = "backgrounds/default.jpg";

    File horizontalLogo = new File("D:\\resources\\logo1-transparent.png");
    String horizontalLogoKey = "assets/horizontal-logo.png";

    @Test
    public void upload() {
//        uploadDefaultFile(defaultAvatar, defaultAvatarKey);
//        uploadDefaultFile(defaultCover, defaultCoverKey);
//        uploadDefaultFile(defaultBackgroundImage, defaultBackgroundImageKey);
        uploadDefaultFile(horizontalLogo, horizontalLogoKey);
    }

    void uploadDefaultFile(File src, String key) {
        try (
                BufferedInputStream bis = new BufferedInputStream(new FileInputStream(src))
        ) {

            String srcName = src.getName();
            UploadFile up = UploadFile.builder()
                    .objectKey(key)
                    .contentType("image/" + srcName.substring(srcName.indexOf('.')))
                    .size(src.length())
                    .inputStream(bis)
                    .build();

            fileStorage.storage(up);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
