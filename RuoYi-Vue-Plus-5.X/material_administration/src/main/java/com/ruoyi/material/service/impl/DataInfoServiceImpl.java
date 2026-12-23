package com.ruoyi.material.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.material.common.Constants;
import com.ruoyi.material.common.PageResult;
import com.ruoyi.material.entity.DataInfo;
import com.ruoyi.material.mapper.DataInfoMapper;
import com.ruoyi.material.service.IDataInfoService;
import com.ruoyi.material.util.FileUtil;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Optional;

@Service
public class DataInfoServiceImpl implements IDataInfoService {
    private static final Logger log = LoggerFactory.getLogger(DataInfoServiceImpl.class);

    @Autowired
    private DataInfoMapper mapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer create(DataInfo info) {//创建资料
        // 自动填充
        info.setCreateTime(new Date());
        info.setUpdateTime(new Date());
        info.setCreateBy(info.getUserId());
        info.setUpdateBy(info.getUserId());
        info.setDelFlag(Constants.DEL_FLAG_EXIST);
        // 默认收藏状态为未收藏（数据库列为 NOT NULL）
        if (info.getIsLiked() == null) info.setIsLiked(0);

        // 计算 storageName / filePath / fileSize / ext
        String storage = info.getStorageName();
        if (storage == null || storage.trim().isEmpty()) {
            storage = FileUtil.uniqueStorageName(info.getUserId(), info.getOriginalName());
            info.setStorageName(storage);
        }
        info.setFilePath("/database/" + info.getUserId() + "/" + info.getStorageName());
        info.setFileSize(FileUtil.fileSizeBytes(info.getUserId(), info.getStorageName()));
        info.setFileExt(FileUtil.fileExt(info.getStorageName()));

        int rows = mapper.insert(info);
        log.info("新增资料，userId={}, originalName={}, id={}", info.getUserId(), info.getOriginalName(), info.getFileId());
        return rows > 0 ? info.getFileId() : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer createWithUpload(String userId, MultipartFile file, String tagType) throws Exception {//上传资料
        // 保存文件到本地
        String storageName = FileUtil.saveUploadFile(userId, file);
        String originalName = file.getOriginalFilename();

        // 构建 DataInfo 对象
        DataInfo info = new DataInfo();
        info.setUserId(userId);
        info.setOriginalName(originalName);
        info.setStorageName(storageName);
        info.setTagType(tagType != null ? tagType : "全部");

        // 使用 create 方法保存数据库记录
        return create(info);
    }

    @Override
    public PageResult<DataInfo> pageList(int pageNum, int pageSize, String userId, Integer isLiked, String tagType) { //返回查找
        QueryWrapper<DataInfo> qw = new QueryWrapper<>();
        qw.eq("del_flag", Constants.DEL_FLAG_EXIST);
        if (userId != null) qw.eq("user_id", userId);//按照ID查询
        if (isLiked != null) qw.eq("is_liked", isLiked);//按照收藏状态查询
        if (tagType != null && !"全部".equals(tagType)) qw.eq("tag_type", tagType);//按照id加tag_type查询
        // 这里的组合查询自然覆盖以下场景：
        // 1) userId + isLiked
        // 2) userId + isLiked + tagType
        qw.orderByDesc("update_time");

        Page<DataInfo> page = new Page<>(pageNum, pageSize);
        Page<DataInfo> res = mapper.selectPage(page, qw);
        return new PageResult<>(res.getTotal(), res.getRecords());
    }

    @Override
    public Optional<DataInfo> getById(Integer id) {
        if (id == null) return Optional.empty();
        QueryWrapper<DataInfo> qw = new QueryWrapper<>();
        qw.eq("file_id", id).eq("del_flag", Constants.DEL_FLAG_EXIST);
        DataInfo d = mapper.selectOne(qw);
        return Optional.ofNullable(d);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean update(Integer id, DataInfo info) {
        if (id == null) return false;
        DataInfo exist = mapper.selectById(id);
        if (exist == null || Constants.DEL_FLAG_DELETED == exist.getDelFlag()) return false;

        // 覆盖可修改字段：user_id, original_name, tag_type, is_liked, link, summary
        String oldUserId = exist.getUserId();
        boolean userIdChanged = info.getUserId() != null && !info.getUserId().equals(oldUserId);
        if (info.getUserId() != null) exist.setUserId(info.getUserId());
        if (info.getOriginalName() != null) exist.setOriginalName(info.getOriginalName());
        if (info.getTagType() != null) exist.setTagType(info.getTagType());
        if (info.getIsLiked() != null) exist.setIsLiked(info.getIsLiked());
        if (info.getLink() != null) exist.setLink(info.getLink());
        if (info.getSummary() != null) exist.setSummary(info.getSummary());

        if (userIdChanged && exist.getStorageName() != null) {
            String newUserId = exist.getUserId();
            java.nio.file.Path oldPath = FileUtil.userBase(oldUserId).resolve(exist.getStorageName());
            java.nio.file.Path newDir = FileUtil.userBase(newUserId);
            java.nio.file.Path newPath = newDir.resolve(exist.getStorageName());
            try {
                java.nio.file.Files.createDirectories(newDir);
                if (java.nio.file.Files.exists(oldPath)) {
                    java.nio.file.Files.move(oldPath, newPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
                exist.setFilePath("/database/" + newUserId + "/" + exist.getStorageName());
            } catch (Exception e) {
                log.error("编辑资料时迁移文件路径失败，id={}, oldUserId={}, newUserId={}", id, oldUserId, newUserId, e);
                return false;
            }
        }
        exist.setUpdateBy(info.getUserId() != null ? info.getUserId() : exist.getUserId());
        exist.setUpdateTime(new Date());

        int rows = mapper.updateById(exist);
        log.info("更新资料 id={}, updater={}", id, info.getUpdateBy());
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean softDelete(Integer id, String operator) {
        if (id == null) return false;
        DataInfo exist = mapper.selectById(id);
        if (exist == null || Constants.DEL_FLAG_DELETED == exist.getDelFlag()) return false;
        exist.setDelFlag(Constants.DEL_FLAG_DELETED);
        exist.setDelTime(new Date());
        exist.setUpdateBy(operator);
        exist.setUpdateTime(new Date());
        int rows = mapper.updateById(exist);
        log.info("软删除资料 id={}, operator={}", id, operator);
        return rows > 0;
    }
}
