package com.polio.fileproxy.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String uploadFile(MultipartFile file, String bucketName);
    String uploadFile(MultipartFile file);
    String uploadFile(MultipartFile file, ResponseType type);
    String getPreSignedUrl(String filePath);
    String getPublicUrl(String key);
}
