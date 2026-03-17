package com.Hqm.file.service;

import com.Hqm.api.dto.file.FileUploadResultDTO;
import com.Hqm.file.config.FileBizType;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

public interface FileStorageService {
    FileUploadResultDTO upload(FileBizType bizType, MultipartFile file);

    InputStream getObject(String objectName);
    String resolveContentType(String objectName);
}
