package com.Hqm.file.controller;

import com.Hqm.api.dto.file.FileUploadResultDTO;
import com.Hqm.file.config.FileBizType;
import com.Hqm.file.service.FileStorageService;
import io.minio.MinioClient;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired
    private FileStorageService fileService;

    @Autowired
    private MinioClient minioClient;

    /**
     * 上传文件
     * @param file
     * @param bizType 商品类型
     * @return
     */
    @PostMapping("/upload")
    public FileUploadResultDTO upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("bizType") FileBizType bizType) {

        return fileService.upload(bizType, file);

    }


    /**
     * 预览文件
     * @param request
     * @param response
     */

    @GetMapping("/preview/**")
    public void preview(HttpServletRequest request,
                        HttpServletResponse response) {

        String uri = request.getRequestURI();
        String objectName = uri.substring("/file/preview/".length());

        try (InputStream in = fileService.getObject(objectName)) {
            response.setContentType(fileService.resolveContentType(objectName));
            StreamUtils.copy(in, response.getOutputStream());
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 下载文件
     * @param objectName
     * @param response
     */
    @GetMapping("/download")
    public void download(@RequestParam String objectName,
                         HttpServletResponse response) {

        try (InputStream in = fileService.getObject(objectName)) {

            response.setContentType("application/octet-stream");
            response.setHeader(
                    "Content-Disposition",
                    "attachment; filename=\"" + objectName.substring(objectName.lastIndexOf("/") + 1) + "\""
            );

            StreamUtils.copy(in, response.getOutputStream());

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

}
