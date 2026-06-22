package com.polio.fileproxy.controller;

import com.polio.fileproxy.service.FileStorageService;
import com.polio.fileproxy.service.ResponseType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "File", description = "파일 업로드 및 관리 API")
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileStorageService fileStorageService;

    @Operation(
        summary = "파일 업로드",
        description = "S3에 파일을 업로드하고 ResponseType에 따라 KEY 또는 PUBLIC_URL을 반환합니다.",
        parameters = {
            @Parameter(name = "type", in = ParameterIn.PATH, description = "응답 타입 (KEY: S3 key만 반환, PUBLIC_URL: 공개 URL 반환)", required = true, schema = @Schema(implementation = ResponseType.class)),
            @Parameter(name = "file", in = ParameterIn.DEFAULT, description = "업로드할 파일", required = true, content = @Content(mediaType = "multipart/form-data"))
        },
        responses = {
            @ApiResponse(responseCode = "200", description = "업로드 성공", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string", description = "S3 key 또는 공개 URL")))
        }
    )
    @PostMapping("/upload/{type}")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file, @PathVariable ResponseType type) {
        String result = fileStorageService.uploadFile(file, type);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body(result);
    }

    @Operation(
        summary = "Presigned URL 생성 및 리다이렉트",
        description = "S3 key를 받아 presigned URL을 생성하고 302 리다이렉트합니다.",
        parameters = {
            @Parameter(name = "filePath", in = ParameterIn.QUERY, description = "S3 key 또는 파일 경로", required = true, schema = @Schema(type = "string"))
        },
        responses = {
            @ApiResponse(responseCode = "302", description = "S3 presigned URL로 리다이렉트")
        }
    )
    @GetMapping("/presigned-url")
    public ResponseEntity<String> getPreSignedUrl(@RequestParam("filePath") String filePath) {
        String preSignedUrl = fileStorageService.getPreSignedUrl(filePath);
        // 리다이렉트 대신 URL 문자열만 반환 (200 OK)
        return ResponseEntity.ok(preSignedUrl);
    }
}
