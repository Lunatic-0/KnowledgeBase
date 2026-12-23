package com.ruoyi.material.dto;

import org.springframework.web.multipart.MultipartFile;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * 文件上传 DTO
 */
public class DataInfoUploadDTO {
    @NotBlank(message = "userId 不能为空")
    // @Pattern(regexp = "^[A-Za-z0-9@.&#$%]+$", message = "userId 包含非法字符")
    private String userId;

    @NotNull(message = "文件不能为空")
    private MultipartFile file;

    @NotBlank(message = "tag_type 不能为空")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5A-Za-z]+$", message = "tag_type 仅支持中英文且不允许空格")
    private String tagType = "全部";

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public MultipartFile getFile() { return file; }
    public void setFile(MultipartFile file) { this.file = file; }
    public String getTagType() { return tagType; }
    public void setTagType(String tagType) { this.tagType = tagType; }
}
