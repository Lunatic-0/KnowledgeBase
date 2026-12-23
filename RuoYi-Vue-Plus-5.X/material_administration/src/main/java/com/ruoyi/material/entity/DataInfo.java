package com.ruoyi.material.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

/**
 * 数据库实体：material_data
 */
@TableName("material_data")
public class DataInfo {
    @TableId(value = "file_id", type = IdType.AUTO)
    private Integer fileId;

    @TableField("user_id")
    private String userId;

    @TableField("original_name")
    private String originalName;

    @TableField("storage_name")
    private String storageName;

    @TableField("file_path")
    private String filePath;

    @TableField("file_size")
    private Double fileSize;

    @TableField("file_ext")
    private String fileExt;

    @TableField("tag_type")
    private String tagType;

    @TableField("create_by")
    private String createBy;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_by")
    private String updateBy;

    @TableField("update_time")
    private Date updateTime;

    @TableField("del_flag")
    private Integer delFlag;

    @TableField("del_time")
    private Date delTime;

    @TableField("is_liked")
    private Integer isLiked;

    @TableField("link")
    private String link;

    @TableField("summary")
    private String summary;

    public Integer getFileId() { return fileId; }
    public void setFileId(Integer fileId) { this.fileId = fileId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    public String getStorageName() { return storageName; }
    public void setStorageName(String storageName) { this.storageName = storageName; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public Double getFileSize() { return fileSize; }
    public void setFileSize(Double fileSize) { this.fileSize = fileSize; }
    public String getFileExt() { return fileExt; }
    public void setFileExt(String fileExt) { this.fileExt = fileExt; }
    public String getTagType() { return tagType; }
    public void setTagType(String tagType) { this.tagType = tagType; }
    public String getCreateBy() { return createBy; }
    public void setCreateBy(String createBy) { this.createBy = createBy; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public String getUpdateBy() { return updateBy; }
    public void setUpdateBy(String updateBy) { this.updateBy = updateBy; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
    public Integer getDelFlag() { return delFlag; }
    public void setDelFlag(Integer delFlag) { this.delFlag = delFlag; }
    public Date getDelTime() { return delTime; }
    public void setDelTime(Date delTime) { this.delTime = delTime; }
    public Integer getIsLiked() { return isLiked; }
    public void setIsLiked(Integer isLiked) { this.isLiked = isLiked; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
