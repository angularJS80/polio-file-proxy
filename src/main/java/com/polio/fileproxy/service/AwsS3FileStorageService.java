package com.polio.fileproxy.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AwsS3FileStorageService implements FileStorageService {

    private final S3Client s3Client;
    private final software.amazon.awssdk.services.s3.presigner.S3Presigner s3Presigner;

    @Value("${cloud.aws.s3.bucket}")
    private String bucketName;

    @Value("${cloud.aws.s3.endpoint}")
    private String endpoint;

    @Override
    public String uploadFile(MultipartFile file, String bucketName) {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String s3FileName = UUID.randomUUID().toString() + extension;

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3FileName)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        } catch (IOException e) {
            throw new RuntimeException("파일 업로드 실패", e);
        }

        return s3FileName;
    }

    public String uploadFile(MultipartFile file) {
        return uploadFile(file, this.bucketName);
    }

    @Override
    public String uploadFile(MultipartFile file, ResponseType type) {
        String key = uploadFile(file);
        
        if (ResponseType.PUBLIC_URL == type) {
            return getPublicUrl(key);
        }
        
        return key;
    }

    @Override
    public String getPublicUrl(String key) {
        return buildFilePath(key);
    }

    @Override
    public String getPreSignedUrl(String key) {
        String presignedUrl = s3Presigner.presignGetObject(builder -> builder
                .getObjectRequest(GetObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .build())
                .signatureDuration(Duration.ofHours(1)))
                .url()
                .toString();

        return convertToPathStyle(presignedUrl);
    }

    private String convertToPathStyle(String presignedUrl) {
        URI uri = URI.create(presignedUrl);
        String host = uri.getHost();
        String path = uri.getPath();
        String query = uri.getRawQuery();

        // Virtual-hosted style: https://bucket.endpoint/bucket/key
        // Path-style: https://endpoint/bucket/key
        if (host != null && host.startsWith(bucketName + ".")) {
            String newHost = host.substring(bucketName.length() + 1);
            // path에서 중복된 버킷 이름 제거: /bucket/key -> /key
            String newPath = path.substring(bucketName.length());
            return URI.create(endpoint).resolve(newPath).toString() + (query != null ? "?" + query : "");
        }

        return presignedUrl;
    }

    public String buildFilePath(String fileName) {
        return String.format("%s/%s/%s", endpoint.replaceAll("/$", ""), bucketName, fileName);
    }
}