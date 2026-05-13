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
public class OSSTest {

    File testSrc = new File("C:\\Users\\lenovo\\Desktop\\boy\\demo.png");
    String testObjectKey = "demo/demo.png";

    @Resource
    private FileStorage fileStorage;

    @Test
    void uploadTest() {
        try (
                BufferedInputStream bis = new BufferedInputStream(new FileInputStream(testSrc))
        ) {

            UploadFile up = UploadFile.builder()
                    .originalFilename("demo.png").objectKey("demo/demo.png").contentType("image/png").size(testSrc.length()).inputStream(bis).build();

            fileStorage.storage(up);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    File defaultAvatar = new File("D:\\resources\\default.jpg");
    String defaultAvatarKey = "avatars/default.jpg";

    void uploadDefaultAvatar() {
        try (
                BufferedInputStream bis = new BufferedInputStream(new FileInputStream(defaultAvatar))
        ) {

            UploadFile up = UploadFile.builder()
                    .originalFilename("demo.png")
                    .objectKey(defaultAvatarKey)
                    .contentType("image/png")
                    .size(defaultAvatar.length())
                    .inputStream(bis)
                    .build();

            fileStorage.storage(up);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    File defaultCover = new File("D:\\resources\\hushui.jpg");
    String defaultCoverKey = "covers/default.jpg";

    @Test
    void uploadDefaultCover() {
        try (
                BufferedInputStream bis = new BufferedInputStream(new FileInputStream(defaultCover))
        ) {

            UploadFile up = UploadFile.builder()
                    .originalFilename("demo.png")
                    .objectKey(defaultCoverKey)
                    .contentType("image/png")
                    .size(defaultCover.length())
                    .inputStream(bis)
                    .build();

            fileStorage.storage(up);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    @Test
    void deleteTest() {
        fileStorage.delete(testObjectKey);
    }

    @Test
    void getUrlTest() {
        String url = fileStorage.getUrl(testObjectKey);
        System.out.println(url);
    }
}
