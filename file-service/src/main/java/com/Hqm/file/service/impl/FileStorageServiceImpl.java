package com.Hqm.file.service.impl;

import com.Hqm.api.dto.file.FileUploadResultDTO;
import com.Hqm.common.exception.BusinessException;
import com.Hqm.common.exception.StatusCode;
import com.Hqm.file.config.FileBizType;
import com.Hqm.file.service.FileStorageService;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.ErrorResponseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

/**
 * @author: Hqm
 * @date: 2026/2/5 20:22
 */
@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Autowired
    private MinioClient minioClient;

    @Value("${minio.bucket}")
    private String bucket;

    @Value("${minio.endpoint}")
    private String endpoint;

    private String resolveDir(FileBizType bizType) {
        return switch (bizType) {
            case A -> "product";
            case B -> "course";
            case C -> "custom";
        };
    }

    /**
     * 文件上传
     * @param bizType
     * @param file
     * @return
     */
    @Override
    public FileUploadResultDTO upload(FileBizType bizType, MultipartFile file) {

        try {
            // 1️⃣ 获取后缀（防御写法）
            String originalName = file.getOriginalFilename();
            String suffix = "";
            if (originalName != null && originalName.contains(".")) {
                suffix = originalName.substring(originalName.lastIndexOf("."));
            }

            // 2️⃣ 生成 objectName（核心规则）
            String objectName =
                    resolveDir(bizType)
                            + "/"
                            + UUID.randomUUID()
                            + suffix;

            // 3️⃣ 上传到 MinIO
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );

            // 4️⃣ 返回结果
            FileUploadResultDTO result = new FileUploadResultDTO();
            result.setObjectName(objectName);
            result.setUrl(endpoint + "/" + bucket + "/" + objectName);

            return result;

        } catch (Exception e) {
            throw new BusinessException(StatusCode.FILE_UPLOAD_FAILED);
        }
    }

    /**
     * 文件下载
     * @param objectName
     * @return
     */
    @Override
    public InputStream getObject(String objectName) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build()
            );
        } catch (ErrorResponseException e) {
            if (e.errorResponse() != null
                    && "NoSuchKey".equals(e.errorResponse().code())) {
                throw new BusinessException(StatusCode.FILE_NOT_FOUND);
            }
            throw new BusinessException(StatusCode.FILE_READ_FAILED);
        } catch (Exception e) {
            throw new BusinessException(StatusCode.FILE_READ_FAILED);
        }
    }

    @Override
    public String resolveContentType(String objectName) {
        if (objectName.endsWith(".png")) return "image/png";
        if (objectName.endsWith(".jpg") || objectName.endsWith(".jpeg")) return "image/jpeg";
        if (objectName.endsWith(".gif")) return "image/gif";
        return "application/octet-stream";
    }
}
