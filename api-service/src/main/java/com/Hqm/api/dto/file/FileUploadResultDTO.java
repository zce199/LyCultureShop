package com.Hqm.api.dto.file;

import lombok.Data;

@Data
public class FileUploadResultDTO {
    /**
     * MinIO 中的对象名（存数据库用）
     * 例如：a/uuid.jpg
     */
    private String objectName;

    /**
     * 可直接访问的完整 URL
     */
    private String url;

}
