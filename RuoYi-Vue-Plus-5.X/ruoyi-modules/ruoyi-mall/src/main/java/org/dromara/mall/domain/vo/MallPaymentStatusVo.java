package org.dromara.mall.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付状态查询结果。
 */
@Data
public class MallPaymentStatusVo
    implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 商户订单号。
     */
    private String orderNo;

    /**
     * 本地支付流水号。
     */
    private String paymentNo;

    /**
     * 支付渠道。
     */
    private String channel;

    /**
     * 应付金额。
     */
    private BigDecimal amount;

    /**
     * 实际到账金额。
     */
    private BigDecimal receiptAmount;

    /**
     * 本地支付状态。
     */
    private String paymentStatus;

    /**
     * 本地订单状态。
     */
    private String orderStatus;

    /**
     * 支付宝原始交易状态。
     */
    private String tradeStatus;

    /**
     * 支付宝交易号。
     */
    private String alipayTradeNo;

    /**
     * 支付成功时间。
     */
    private LocalDateTime paidTime;
}
