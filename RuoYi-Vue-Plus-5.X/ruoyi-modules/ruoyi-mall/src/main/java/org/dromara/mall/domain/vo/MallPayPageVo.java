package org.dromara.mall.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 创建支付宝支付页面返回对象
 */
@Data
public class MallPayPageVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 商户订单号
     */
    private String orderNo;

    /**
     * 本地支付流水号
     */
    private String paymentNo;

    /**
     * 本地支付状态
     */
    private String paymentStatus;

    /**
     * 支付宝自动提交表单
     */
    private String payForm;
}
