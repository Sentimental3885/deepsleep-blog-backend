package com.sentiexception.infrastructure.file.storage;

import com.sentiexception.infrastructure.file.model.UploadFile;

public interface FileStorage {

    void storage(UploadFile uploadFile);

    void delete(String objectKey);

    String getUrl(String objectKey);

    default void deleteQuietly(String objectKey) {
        try {
            delete(objectKey);
        } catch (RuntimeException ignored) {
            // Ignore cleanup failure to preserve the original profile update error.
        }
    }
}
