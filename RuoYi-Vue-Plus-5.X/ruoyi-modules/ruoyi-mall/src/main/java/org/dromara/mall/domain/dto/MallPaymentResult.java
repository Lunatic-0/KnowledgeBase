package org.dromara.mall.domain.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 支付宝主动查询结果。
 */
@Data
@Builder
public class MallPaymentResult
    implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 商户订单号。
     */
    private String orderNo;

    /**
     * 支付宝交易号。
     */
    private String alipayTradeNo;

    /**
     * 支付宝交易状态。
     */
    private String tradeStatus;

    /**
     * 支付宝订单金额。
     */
    private BigDecimal totalAmount;

    /**
     * 实际到账金额。
     */
    private BigDecimal receiptAmount;

    /**
     * 支付宝买家ID。
     */
    private String buyerId;
}
