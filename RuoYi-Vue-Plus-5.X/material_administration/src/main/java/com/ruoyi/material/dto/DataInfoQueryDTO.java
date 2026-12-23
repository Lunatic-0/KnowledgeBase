package com.ruoyi.material.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

/**
 * 分页查询 DTO
 */
public class DataInfoQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    private String userId;

    @Min(value = 0, message = "is_liked 必须为 0 或 1")
    @Max(value = 1, message = "is_liked 必须为 0 或 1")
    private Integer isLiked;

    private String tagType;

    public Integer getPageNum() { return pageNum; }
    public void setPageNum(Integer pageNum) { this.pageNum = pageNum; }
    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public Integer getIsLiked() { return isLiked; }
    public void setIsLiked(Integer isLiked) { this.isLiked = isLiked; }
    public String getTagType() { return tagType; }
    public void setTagType(String tagType) { this.tagType = tagType; }
}
