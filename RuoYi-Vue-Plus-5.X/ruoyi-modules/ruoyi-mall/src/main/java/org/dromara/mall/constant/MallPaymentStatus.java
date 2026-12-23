package org.dromara.mall.constant;

/**
 * 本地支付流水状态
 */
public interface MallPaymentStatus {

    /**
     * 待支付
     */
    String PENDING = "pending";

    /**
     * 支付成功
     */
    String SUCCESS = "success";

    /**
     * 已关闭
     */
    String CLOSED = "closed";

    /**
     * 已退款
     */
    String REFUNDED = "refunded";
}
