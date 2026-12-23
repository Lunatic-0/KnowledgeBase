package com.ruoyi.material.service;

import com.ruoyi.material.common.PageResult;
import com.ruoyi.material.entity.DataInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

/**
 * Service 接口：资料管理
 */
public interface IDataInfoService {
    Integer create(DataInfo info);//创建资料
    Integer createWithUpload(String userId, MultipartFile file, String tagType) throws Exception;
    PageResult<DataInfo> pageList(int pageNum, int pageSize, String userId, Integer isLiked, String tagType);
    Optional<DataInfo> getById(Integer id);
    boolean update(Integer id, DataInfo info);
    boolean softDelete(Integer id, String operator);
}
