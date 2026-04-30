package com.sentiexception.infrastructure.file.storage;

import com.sentiexception.infrastructure.file.model.UploadFile;
import com.sentiexception.infrastructure.oss.AliyunOSSOperator;
import com.sentiexception.infrastructure.oss.OssDeleteException;
import com.sentiexception.infrastructure.oss.OssUploadException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AliyunOSSFileStorage implements FileStorage {

    private final AliyunOSSOperator ossOperator;

    @Override
    public void storage(UploadFile uploadFile) throws OssUploadException {
        ossOperator.upload(uploadFile.objectKey(), uploadFile.inputStream());
    }

    @Override
    public void delete(String objectKey) throws OssDeleteException {
        ossOperator.delete(objectKey);
    }

    @Override
    public String getUrl(String objectKey) {
        return ossOperator.generatePresignedUrl(objectKey);
    }

}
