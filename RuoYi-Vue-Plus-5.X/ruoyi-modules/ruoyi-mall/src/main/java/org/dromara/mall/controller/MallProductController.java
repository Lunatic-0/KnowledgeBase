package org.dromara.mall.controller;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.mall.domain.bo.MallProductQueryBo;
import org.dromara.mall.domain.vo.MallProductVo;
import org.dromara.mall.service.IMallProductService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端商城商品接口。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/mall/products")
public class MallProductController {

    private final IMallProductService productService;

    /**
     * 查询已上架商品。
     */
    @GetMapping
    public TableDataInfo<MallProductVo> list(
        MallProductQueryBo bo,
        PageQuery pageQuery
    ) {
        return productService.queryOnlinePage(bo, pageQuery);
    }

    /**
     * 查询已上架商品详情。
     */
    @GetMapping("/{id}")
    public R<MallProductVo> detail(
        @NotNull(message = "商品ID不能为空")
        @PathVariable Long id
    ) {
        return R.ok(productService.queryOnlineById(id));
    }
}
