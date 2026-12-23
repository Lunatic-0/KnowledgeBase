package org.dromara.mall.controller;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.mall.domain.vo.MallPayPageVo;
import org.dromara.mall.domain.vo.MallPaymentStatusVo;
import org.dromara.mall.service.IMallPayService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商城用户支付接口
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/mall/payments")
public class MallPayController {

    private final IMallPayService mallPayService;

    /**
     * 创建支付宝电脑网站支付页面。
     */
    @PostMapping("/{orderNo}/alipay")
    public R<MallPayPageVo> createAlipayPage(
        @NotBlank(message = "订单号不能为空")
        @PathVariable String orderNo
    ) {
        return R.ok(
            mallPayService.createAlipayPage(orderNo)
        );
    }

    /**
     * 查询支付宝交易并同步本地状态。
     */
    @GetMapping("/{orderNo}/status")
    public R<MallPaymentStatusVo> queryPayment(
        @NotBlank(message = "订单号不能为空")
        @PathVariable String orderNo
    ) {
        return R.ok(
            mallPayService.queryPayment(orderNo)
        );
    }
}
