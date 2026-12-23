package org.dromara.mall.constant;

/**
 * 商城订单状态
 */
public interface MallOrderStatus {

    /**
     * 待支付
     */
    String PENDING = "pending";

    /**
     * 已支付
     */
    String PAID = "paid";

    /**
     * 已交付
     */
    String DELIVERED = "delivered";

    /**
     * 已关闭
     */
    String CLOSED = "closed";

    /**
     * 已退款
     */
    String REFUNDED = "refunded";
}
