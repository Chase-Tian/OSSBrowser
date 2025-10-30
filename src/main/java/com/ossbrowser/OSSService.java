package com.ossbrowser;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.Protocol;
import com.amazonaws.SdkClientException;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author
 * @Date 2025-10-22 09:35
 */
public class OSSService {
    private String accessKey;
    private String secretKey;
    private String endpoint;
    private String zone;
    private String bucket;
    private String path;

    private AmazonS3 s3Client;

    public OSSService(String accessKey, String secretKey, String endpoint, String zone, String bucket, String path) {
        this.accessKey = accessKey;
        this.secretKey = secretKey;
        this.endpoint = endpoint;
        this.zone = zone;
        this.bucket = bucket;
        this.path = path;
        initializeClient();
    }

    private void initializeClient() {
        // TODO: 初始化AWS S3客户端
        BasicAWSCredentials credentials = new BasicAWSCredentials(accessKey, secretKey);
        ClientConfiguration clientConfig = new ClientConfiguration();
        // 凭证验证方式
        clientConfig.setSignerOverride("AWSS3V4SignerType");
        // 访问协议
        clientConfig.setProtocol(Protocol.HTTP);
        s3Client = AmazonS3ClientBuilder.standard()
                .withCredentials(new AWSStaticCredentialsProvider(credentials))
                .withClientConfiguration(clientConfig)
                .withChunkedEncodingDisabled(true)
                .withEndpointConfiguration(
                        new AwsClientBuilder.EndpointConfiguration(endpoint, zone))
                .withPathStyleAccessEnabled(true)
                // 是否使用路径方式，是的话s3.xxx.sn/bucketname
                .withPayloadSigningEnabled(true)
                .build();
    }

    public List<FileItem> listFiles(String path, String selectKey) {
        // TODO: 实现列出指定路径下的文件和文件夹
        // 使用AWS S3 SDK的listObjects方法
        System.out.println("Listing files，path: " + path + ", selectKey: " + selectKey);

        List<FileItem> files = new ArrayList<>();
        ListObjectsV2Request request = new ListObjectsV2Request();
        request.setBucketName(bucket);
        request.setPrefix(path);
        if (selectKey != null && !selectKey.isEmpty()) {
            request.setPrefix(selectKey.trim());
        }
        request.setMaxKeys(1000);

        ListObjectsV2Result listObjectsV2Result = s3Client.listObjectsV2(request);
        List<S3ObjectSummary> objectSummaries = listObjectsV2Result.getObjectSummaries();
        for (S3ObjectSummary objectSummary : objectSummaries) {
            String objectKey = objectSummary.getKey();
            String[] objectKeyArray = objectKey.split("/");

            String fileName = objectKeyArray[objectKeyArray.length - 1];

            String filePath = objectKey.replace(fileName, "");

            files.add(new FileItem(fileName, filePath, objectSummary.getSize(), objectSummary.getLastModified(), !fileName.contains(".")));
        }

        if (!files.isEmpty()) {
            // 添加排序：文件夹在前，按名称排序
            files.sort((f1, f2) -> {
                // 文件夹优先
                if (f1.isDirectory() && !f2.isDirectory()) {
                    return -1;
                } else if (!f1.isDirectory() && f2.isDirectory()) {
                    return 1;
                }
                // 相同类型按修改时间倒序
                return f2.getLastModified().compareTo(f1.getLastModified());
            });

        }

        return files;
    }

    public boolean downloadFile(String key, File localFile) {
        // TODO: 实现文件下载
        // 使用AWS S3 SDK的getObject方法
        System.out.println("Downloading file: " + key);

        boolean success = false;
        FileOutputStream fos = null;
        try {
            S3ObjectInputStream objectInputStream = s3Client.getObject(bucket, key).getObjectContent();
            if (objectInputStream != null) {
                fos = new FileOutputStream(localFile);
                int len;
                byte[] bytes = new byte[4096];
                while ((len = objectInputStream.read(bytes)) != -1) {
                    fos.write(bytes, 0, len);
                }
                fos.flush();
                fos.close();
                success = true;
            } else {
                success = false;
            }
        } catch (Exception e) {
            System.out.println("s3Client.getObject error: " + e.getMessage());
            success = false;
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                }
            }
        }
        return success;
    }

    public boolean uploadFile(File localFile, String key) {
        // TODO: 实现文件上传
        // 使用AWS S3 SDK的putObject方法
        System.out.println("uploadFile " + localFile.getAbsolutePath() + " to " + key);

        try {
            s3Client.putObject(bucket, key, localFile);
        } catch (SdkClientException e) {
            System.out.println("putObject error: " + e.getMessage());
            return false;
        }
        return true;
    }

    public boolean deleteFile(String key) {
        // TODO: 实现文件删除
        // 使用AWS S3 SDK的deleteObject方法
        System.out.println("deleteFile key:" + key);

        s3Client.deleteObject(bucket, key);
        return true;
    }

    // 添加搜索方法
    public List<FileItem> searchFiles(String searchText) {
        // TODO: 实现全Bucket范围的文件搜索
        // 这里需要递归搜索所有文件，或者使用S3的listObjectsV2配合prefix
        System.out.println("搜索文件: " + searchText);

        List<FileItem> allFiles = listFiles(null, searchText);
        List<FileItem> searchResults = new ArrayList<>();

        for (FileItem file : allFiles) {
            searchResults.add(file);
        }

        return searchResults;
    }
}
