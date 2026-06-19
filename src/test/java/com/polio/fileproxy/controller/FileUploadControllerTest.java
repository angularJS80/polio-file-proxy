package com.polio.fileproxy.controller;

import com.polio.fileproxy.service.FileStorageService;
import com.polio.fileproxy.service.ResponseType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FileUploadController.class)
class FileUploadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FileStorageService fileStorageService;

    @Test
    void uploadFile_returnsFilePath() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", "test content".getBytes());
        String key = "test-uuid.jpg";

        when(fileStorageService.uploadFile(any(), eq(ResponseType.KEY))).thenReturn(key);

        mockMvc.perform(multipart("/api/v1/files/upload/KEY")
                        .file(file)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk())
                .andExpect(content().string(key));
    }

    @Test
    void uploadFile_returnsPublicUrl() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", "test content".getBytes());
        String publicUrl = "https://s3.example.com/bucket/test-uuid.jpg";

        when(fileStorageService.uploadFile(any(), eq(ResponseType.PUBLIC_URL))).thenReturn(publicUrl);

        mockMvc.perform(multipart("/api/v1/files/upload/PUBLIC_URL")
                        .file(file)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk())
                .andExpect(content().string(publicUrl));
    }

    @Test
    void getPreSignedUrl_returnsPresignedUrl() throws Exception {
        String filePath = "https://s3.example.com/bucket/test-uuid.jpg";
        String presignedUrl = "https://s3.example.com/bucket/test-uuid.jpg?X-Amz-Signature=abc123";

        when(fileStorageService.getPreSignedUrl(filePath)).thenReturn(presignedUrl);

        mockMvc.perform(get("/api/v1/files/presigned-url")
                        .param("filePath", filePath))
                .andExpect(status().isOk())
                .andExpect(content().string(presignedUrl));
    }
}