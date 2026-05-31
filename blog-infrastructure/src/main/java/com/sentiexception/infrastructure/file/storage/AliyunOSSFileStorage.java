package com.sentiexception.infrastructure.file.storage;

import com.sentiexception.infrastructure.file.exception.FileStorageException;
import com.sentiexception.infrastructure.file.model.UploadFile;
import com.sentiexception.infrastructure.oss.AliyunOSSOperator;
import com.sentiexception.infrastructure.oss.OssException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AliyunOSSFileStorage implements FileStorage {

    private final AliyunOSSOperator ossOperator;

    @Override
    public void storage(UploadFile uploadFile) throws FileStorageException {
        try {
            ossOperator.upload(uploadFile.objectKey(), uploadFile.inputStream());
        } catch (OssException oe) {
            throw new FileStorageException(oe.getMessage(), oe.getCause());
        }
    }

    @Override
    public void delete(String objectKey) throws FileStorageException {
        try {
            ossOperator.delete(objectKey);
        } catch (OssException oe) {
            throw new FileStorageException(oe.getMessage(), oe.getCause());
        }
    }

    @Override
    public String getUrl(String objectKey) {
        return ossOperator.generatePresignedUrl(objectKey);
    }

}
