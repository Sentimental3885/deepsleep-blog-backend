package com.sentiexception.infrastructure.oss;


import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.OSSClientBuilder;
import com.aliyun.sdk.service.oss2.credentials.CredentialsProvider;
import com.aliyun.sdk.service.oss2.credentials.EnvironmentVariableCredentialsProvider;
import com.aliyun.sdk.service.oss2.exceptions.ServiceException;
import com.aliyun.sdk.service.oss2.models.DeleteObjectRequest;
import com.aliyun.sdk.service.oss2.models.DeleteObjectResult;
import com.aliyun.sdk.service.oss2.models.PutObjectRequest;
import com.aliyun.sdk.service.oss2.models.PutObjectResult;
import com.aliyun.sdk.service.oss2.transport.BinaryData;
import org.junit.jupiter.api.Test;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;

public class UploadFileTest {

    File testSrc = new File("C:\\Users\\lenovo\\Desktop\\boy\\demo.png");
    String testObjectKey = "demo/demo.png";

    @Test
    void putObjectTest() {

        String endpoint = "http://file.sentiexception.com";
        String region = "cn-hongkong";
        String bucket = "deepsleep-blog-oss";

        CredentialsProvider provider = new EnvironmentVariableCredentialsProvider();
        try (
                BufferedInputStream bis = new BufferedInputStream(new FileInputStream(testSrc));
                OSSClient client = OSSClient.newBuilder()
                        .credentialsProvider(provider)
                        .endpoint(endpoint)
                        .useCName(true)
                        .region(region)
                        .build()
        ) {

            PutObjectResult result = client.putObject(PutObjectRequest.newBuilder()
                    .bucket(bucket)
                    .key(testObjectKey)
                    .body(BinaryData.fromStream(bis))
                    .build());

            System.out.printf("status code:%d, request id:%s, eTag:%s\n",
                    result.statusCode(), result.requestId(), result.eTag());

        } catch (Exception e) {
            //If the exception is caused by ServiceException, detailed information can be obtained in this way.
             ServiceException se = ServiceException.asCause(e);
             if (se != null) {
                System.out.printf("ServiceException: requestId:%s, errorCode:%s\n", se.requestId(), se.errorCode());
            }
            System.out.printf("error:\n%s", e);
        }
    }

    @Test
    void deleteObjectTest() {

        String endpoint = "http://file.sentiexception.com";
        String region = "cn-hongkong";
        String bucket = "deepsleep-blog-oss";

        CredentialsProvider provider = new EnvironmentVariableCredentialsProvider();
        try (
                OSSClient client = OSSClient.newBuilder()
                        .credentialsProvider(provider)
                        .endpoint(endpoint)
                        .useCName(true)
                        .region(region)
                        .build()
        ) {

            DeleteObjectResult result = client.deleteObject(DeleteObjectRequest.newBuilder()
                    .bucket(bucket)
                    .key(testObjectKey)
                    .build());

            System.out.printf("status code:%d, request id:%s\n",
                    result.statusCode(), result.requestId());

        } catch (Exception e) {
            //If the exception is caused by ServiceException, detailed information can be obtained in this way.
            ServiceException se = ServiceException.asCause(e);
            if (se != null) {
                System.out.printf("ServiceException: requestId:%s, errorCode:%s\n", se.requestId(), se.errorCode());
            }
            System.out.printf("error:\n%s", e);
        }

    }

}
