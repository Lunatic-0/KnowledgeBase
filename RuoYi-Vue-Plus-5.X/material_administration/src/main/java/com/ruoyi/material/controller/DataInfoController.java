package com.ruoyi.material.controller;

import com.ruoyi.material.common.PageResult;
import com.ruoyi.material.common.Result;
import com.ruoyi.material.common.Constants;
import com.ruoyi.material.dto.DataInfoDTO;
import com.ruoyi.material.dto.DataInfoQueryDTO;
import com.ruoyi.material.dto.DataInfoUpdateDTO;
import com.ruoyi.material.entity.DataInfo;
import com.ruoyi.material.service.IDataInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.Optional;

/**
 * 资料管理 Controller
 * 三层架构：Controller 仅负责请求、基础校验、调用 Service、统一返回
 */
@RestController
@RequestMapping("/materials")
@Validated
public class DataInfoController {
    private static final Logger log = LoggerFactory.getLogger(DataInfoController.class);

    @Autowired
    private IDataInfoService service;

    /**
     * 新增资料
     * POST /materials
     */
    @PostMapping
    public Result<Integer> create(@Valid @RequestBody DataInfoDTO dto) {
        // DTO 基础校验已由注解完成
        DataInfo info = new DataInfo();
        info.setUserId(dto.getUserId());
        info.setOriginalName(dto.getOriginalName());
        info.setStorageName(dto.getStorageName());
        info.setTagType(dto.getTagType() == null ? "全部" : dto.getTagType());
        // 可选字段
        if (dto.getIsLiked() != null) info.setIsLiked(dto.getIsLiked());
        if (dto.getLink() != null) info.setLink(dto.getLink());
        if (dto.getSummary() != null) info.setSummary(dto.getSummary());

        Integer id = service.create(info);
        if (id == null) return Result.fail("新增失败");
        return Result.ok(id);
    }

    /**
     * 文件上传接口
     * POST /materials/upload
     * Content-Type: multipart/form-data
     * 参数: userId, file, tagType
     */
    @PostMapping("/upload")
    public Result<Integer> upload(@RequestParam String userId,
                                   @RequestParam MultipartFile file,
                                   @RequestParam(value = "tagType", required = false) String tagType) {
        try {
            if (userId == null || userId.trim().isEmpty()) {
                return Result.fail("userId 不能为空");
            }
            // if (!userId.matches("^[A-Za-z0-9@.&#$%]+$")) {
            //     return Result.fail("userId 包含非法字符");
            // }
            if (file == null || file.isEmpty()) {
                return Result.fail("请选择文件");
            }
            if (tagType != null && !tagType.trim().isEmpty() && !tagType.matches("^[\\u4e00-\\u9fa5A-Za-z]+$")) {
                return Result.fail("tag_type 仅支持中英文且不允许空格");
            }

            Integer id = service.createWithUpload(userId, file, tagType == null ? "全部" : tagType);
            if (id == null) return Result.fail("上传失败");
            log.info("文件上传成功，userId={}, fileName={}, id={}", userId, file.getOriginalFilename(), id);
            return Result.ok(id);
        } catch (Exception e) {
            log.error("文件上传异常，userId={}", userId, e);
            return Result.fail("上传失败: " + e.getMessage());
        }
    }

    /**
     * 分页列表查询
     * GET /materials?pageNum=&pageSize=&userId=&tagType=
     */
    @GetMapping
    public Result<PageResult<DataInfo>> pageList(@Validated DataInfoQueryDTO query) {
        if (query.getUserId() == null) return Result.fail("userId 为必填查询条件");
        PageResult<DataInfo> pr = service.pageList(query.getPageNum(), query.getPageSize(), query.getUserId(), query.getIsLiked(), query.getTagType());
        return Result.ok(pr);
    }

    /**
     * 详情
     */
    @GetMapping("/{id}")
    public Result<DataInfo> detail(@PathVariable("id") Integer id) {
        if (id == null) return Result.fail("id 不能为空");
        Optional<DataInfo> opt = service.getById(id);
        return opt.map(Result::ok).orElse(Result.fail("资料不存在或已删除"));
    }

    /**
     * 编辑
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable("id") Integer id, @Valid @RequestBody DataInfoUpdateDTO dto) {
        if (id == null) return Result.fail("id 不能为空");
        DataInfo info = new DataInfo();
        info.setUserId(dto.getUserId());
        info.setOriginalName(dto.getOriginalName());
        info.setTagType(dto.getTagType());
        // 可选更新字段
        info.setIsLiked(dto.getIsLiked());
        info.setLink(dto.getLink());
        info.setSummary(dto.getSummary());
        boolean ok = service.update(id, info);
        if (!ok) return Result.fail("更新失败，资料不存在或已删除");
        return Result.ok();
    }

    /**
     * 软删除
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable("id") Integer id, @RequestParam(value = "operator", required = false) String operator) {
        if (id == null) return Result.fail("id 不能为空");
        boolean ok = service.softDelete(id, operator == null ? "system" : operator);
        if (!ok) return Result.fail("删除失败，资料不存在或已删除");
        return Result.ok();
    }
}
