package org.dromara.mall.service;

import org.dromara.mall.domain.vo.MallPayPageVo;
import org.dromara.mall.domain.vo.MallPaymentStatusVo;

/**
 * 商城支付服务
 */
public interface IMallPayService {

    /**
     * 创建支付宝电脑网站支付页面。
     *
     * @param orderNo 商户订单号
     * @return 支付表单
     */
    MallPayPageVo createAlipayPage(String orderNo);

    /**
     * 查询支付宝订单并同步本地支付状态。
     *
     * @param orderNo 商户订单号
     * @return 支付状态
     */
    MallPaymentStatusVo queryPayment(String orderNo);
}
