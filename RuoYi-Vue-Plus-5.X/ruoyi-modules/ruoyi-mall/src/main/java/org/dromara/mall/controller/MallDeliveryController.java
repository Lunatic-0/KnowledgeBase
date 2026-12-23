package org.dromara.mall.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.mall.domain.vo.MallDeliveryVo;
import org.dromara.mall.service.IMallDeliveryService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户数字资料交付接口。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/mall/deliveries")
public class MallDeliveryController {

    private final IMallDeliveryService deliveryService;

    /**
     * 查询当前用户的已购资料。
     */
    @GetMapping
    public TableDataInfo<MallDeliveryVo> list(
        PageQuery pageQuery
    ) {
        return deliveryService.queryMyDeliveryPage(
            pageQuery
        );
    }

    /**
     * 按订单号查询交付详情。
     */
    @GetMapping("/{orderNo}")
    public R<MallDeliveryVo> detail(
        @NotBlank(message = "订单号不能为空")
        @PathVariable String orderNo
    ) {
        return R.ok(
            deliveryService.queryMyDelivery(
                orderNo
            )
        );
    }

    /**
     * 判断当前用户是否拥有指定资料。
     */
    @GetMapping("/materials/{materialId}/access")
    public R<Boolean> hasAccess(
        @NotNull(message = "资料ID不能为空")
        @PathVariable Long materialId
    ) {
        return R.ok(
            deliveryService.hasMaterialAccess(
                materialId
            )
        );
    }
}
