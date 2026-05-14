package com.sentiexception.user.image;

import com.sentiexception.common.exception.BizCode;
import com.sentiexception.common.exception.BizException;
import com.sentiexception.infrastructure.file.model.UploadFile;
import com.sentiexception.infrastructure.file.storage.FileStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Component
@RequiredArgsConstructor
public class ImageFileStorage {

    private final FileStorage fileStorage;
    private final ImageFileProperties imageFileProperties;

    public LegalImageType validate(MultipartFile file) {

        validateNotEmpty(file);
        validateSize(file);
        LegalImageType declaredType = validateContentType(file);

        try (InputStream inputStream = file.getInputStream()) {
            LegalImageType actualType = LegalImageType.detectImageType(inputStream);
            if (actualType != declaredType) {
                throw new BizException(BizCode.USER_IMAGE_FILE_TYPE_NOT_SUPPORT);
            }
            return actualType;
        } catch (IOException e) {
            throw new BizException(BizCode.USER_IMAGE_UPLOAD_FAILED);
        }
    }

    private void validateNotEmpty(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException(BizCode.USER_IMAGE_FILE_EMPTY);
        }
    }

    private void validateSize(MultipartFile file) {
        if (file.getSize() > imageFileProperties.maxImageSize().toBytes()) {
            throw new BizException(BizCode.USER_IMAGE_FILE_TOO_LARGE);
        }
    }

    private LegalImageType validateContentType(MultipartFile file) {
        return LegalImageType.fromContentType(file.getContentType());
    }

    public String uploadImageFile(ImageKeys bizType, Long userId, MultipartFile file) {

        LegalImageType imageType = validate(file);
        String objectKey = bizType.build(userId, imageType);

        try (InputStream inputStream = file.getInputStream()) {

            UploadFile uploadFile = UploadFile.builder()
                    .objectKey(objectKey)
                    .contentType(imageType.getContentType())
                    .size(file.getSize())
                    .inputStream(inputStream)
                    .build();

            fileStorage.storage(uploadFile);

        } catch (RuntimeException re) {
            throw new BizException(BizCode.USER_IMAGE_UPLOAD_FAILED, re.getMessage());
        } catch (IOException e) {
            throw new BizException(BizCode.USER_IMAGE_UPLOAD_FAILED);
        }

        return objectKey;
    }

}
