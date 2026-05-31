package com.sentiexception.infrastructure.file.storage;

import com.sentiexception.infrastructure.file.exception.FileStorageException;
import com.sentiexception.infrastructure.file.model.UploadFile;

public interface FileStorage {

    void storage(UploadFile uploadFile) throws FileStorageException;

    void delete(String objectKey) throws  FileStorageException;

    String getUrl(String objectKey);

    default void deleteQuietly(String objectKey) {
        try {
            delete(objectKey);
        } catch (RuntimeException ignored) {
            // Ignore cleanup failure to preserve the original profile update error.
        }
    }
}
