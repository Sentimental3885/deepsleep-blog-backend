package com.sentiexception.infrastructure.file.config;

import com.sentiexception.infrastructure.file.image.ImageFileUpload;
import com.sentiexception.infrastructure.file.storage.AliyunOSSFileStorage;
import com.sentiexception.infrastructure.file.storage.FileStorage;
import com.sentiexception.infrastructure.oss.AliyunOSSOperator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FileConfig {

    @Bean
    public FileStorage fileStorage(AliyunOSSOperator ossOperator) {
        return new AliyunOSSFileStorage(ossOperator);
    }

    @Bean
    public ImageFileUpload imageFileUpload(FileStorage fileStorage) {
        return new ImageFileUpload(fileStorage);
    }
}
