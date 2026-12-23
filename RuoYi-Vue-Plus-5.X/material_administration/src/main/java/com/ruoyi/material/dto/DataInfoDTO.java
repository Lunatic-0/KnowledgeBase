package com.ruoyi.material.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

/**
 * 新增/编辑 DTO
 */
public class DataInfoDTO {
    @NotBlank(message = "user_id 不能为空")
    // @Pattern(regexp = "^[A-Za-z0-9@.&#$%]+$", message = "user_id 包含非法字符")
    private String userId;

    @NotBlank(message = "original_name 不能为空")
    private String originalName;

    // 可选，用户可修改展示名
    private String storageName;

    @Min(value = 0, message = "is_liked 必须为 0 或 1")
    @Max(value = 1, message = "is_liked 必须为 0 或 1")
    private Integer isLiked;

    // 可选链接
    private String link;

    // 可选摘要
    private String summary;

    @Pattern(regexp = "^[\\u4e00-\\u9fa5A-Za-z]+$", message = "tag_type 仅支持中英文且不允许空格")
    private String tagType = "全部";

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    public String getStorageName() { return storageName; }
    public void setStorageName(String storageName) { this.storageName = storageName; }
    public String getTagType() { return tagType; }
    public void setTagType(String tagType) { this.tagType = tagType; }
    public Integer getIsLiked() { return isLiked; }
    public void setIsLiked(Integer isLiked) { this.isLiked = isLiked; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
