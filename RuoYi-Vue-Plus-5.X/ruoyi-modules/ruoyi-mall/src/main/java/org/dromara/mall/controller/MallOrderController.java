package org.dromara.mall.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.mall.domain.bo.MallOrderCreateBo;
import org.dromara.mall.domain.bo.MallOrderQueryBo;
import org.dromara.mall.domain.vo.MallOrderVo;
import org.dromara.mall.service.IMallOrderService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 商城用户订单接口。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/mall/orders")
public class MallOrderController {

    private final IMallOrderService orderService;

    /**
     * 创建待支付订单。
     */
    @PostMapping
    public R<MallOrderVo> createOrder(
        @Valid @RequestBody MallOrderCreateBo bo
    ) {
        return R.ok(
            orderService.createOrder(bo)
        );
    }

    /**
     * 查询当前用户的订单列表。
     */
    @GetMapping
    public TableDataInfo<MallOrderVo> list(
        MallOrderQueryBo bo,
        PageQuery pageQuery
    ) {
        return orderService.queryMyOrderPage(
            bo,
            pageQuery
        );
    }

    /**
     * 查询当前用户的订单详情。
     */
    @GetMapping("/{orderNo}")
    public R<MallOrderVo> detail(
        @NotBlank(message = "订单号不能为空")
        @PathVariable String orderNo
    ) {
        return R.ok(
            orderService.queryMyOrderDetail(
                orderNo
            )
        );
    }
}
