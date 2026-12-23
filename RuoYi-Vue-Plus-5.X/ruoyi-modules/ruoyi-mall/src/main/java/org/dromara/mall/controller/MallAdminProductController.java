package org.dromara.mall.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.dromara.mall.domain.bo.MallProductBo;
import org.dromara.mall.domain.bo.MallProductQueryBo;
import org.dromara.mall.domain.bo.MallProductStatusBo;
import org.dromara.mall.domain.vo.MallProductVo;
import org.dromara.mall.service.IMallProductService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端商城商品接口。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/mall/admin/products")
public class MallAdminProductController extends BaseController {

    private final IMallProductService productService;

    @SaCheckPermission("mall:product:list")
    @GetMapping
    public TableDataInfo<MallProductVo> list(
        MallProductQueryBo bo,
        PageQuery pageQuery
    ) {
        return productService.queryAdminPage(bo, pageQuery);
    }

    @SaCheckPermission("mall:product:query")
    @GetMapping("/{id}")
    public R<MallProductVo> detail(
        @NotNull(message = "商品ID不能为空")
        @PathVariable Long id
    ) {
        return R.ok(productService.queryAdminById(id));
    }

    @RepeatSubmit
    @SaCheckPermission("mall:product:add")
    @PostMapping
    public R<Void> add(
        @Validated(AddGroup.class)
        @RequestBody MallProductBo bo
    ) {
        return toAjax(productService.insertByBo(bo));
    }

    @RepeatSubmit
    @SaCheckPermission("mall:product:edit")
    @PutMapping
    public R<Void> edit(
        @Validated(EditGroup.class)
        @RequestBody MallProductBo bo
    ) {
        return toAjax(productService.updateByBo(bo));
    }

    @RepeatSubmit
    @SaCheckPermission("mall:product:status")
    @PutMapping("/status")
    public R<Void> changeStatus(
        @Valid @RequestBody MallProductStatusBo bo
    ) {
        return toAjax(productService.changeStatus(bo));
    }
}
