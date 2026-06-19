package com.polio.fileproxy.controller;

import com.polio.fileproxy.service.FileStorageService;
import com.polio.fileproxy.service.ResponseType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload/{type}")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file, @PathVariable ResponseType type) {
        String result = fileStorageService.uploadFile(file, type);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/presigned-url")
    public ResponseEntity<String> getPreSignedUrl(@RequestParam("filePath") String filePath) {
        String preSignedUrl = fileStorageService.getPreSignedUrl(filePath);
        return ResponseEntity.ok(preSignedUrl);
    }
}
