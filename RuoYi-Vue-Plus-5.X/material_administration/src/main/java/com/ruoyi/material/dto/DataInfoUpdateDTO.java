package com.ruoyi.material.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * 编辑资料 DTO：仅 fileId 必填，其余字段按需传入。
 */
public class DataInfoUpdateDTO {
    @NotNull(message = "file_id 不能为空")
    private Integer fileId;

    // @Pattern(regexp = "^[A-Za-z0-9@.&#$%]+$", message = "user_id 包含非法字符")
    private String userId;

    private String originalName;

    @Pattern(regexp = "^[\\u4e00-\\u9fa5A-Za-z]+$", message = "tag_type 仅支持中英文且不允许空格")
    private String tagType;

    @Min(value = 0, message = "is_liked 必须为 0 或 1")
    @Max(value = 1, message = "is_liked 必须为 0 或 1")
    private Integer isLiked;

    private String link;

    private String summary;

    public Integer getFileId() { return fileId; }
    public void setFileId(Integer fileId) { this.fileId = fileId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    public String getTagType() { return tagType; }
    public void setTagType(String tagType) { this.tagType = tagType; }
    public Integer getIsLiked() { return isLiked; }
    public void setIsLiked(Integer isLiked) { this.isLiked = isLiked; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}