package org.dromara.mall.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商城支付流水
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mall_payment")
public class MallPayment extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    private Long id;

    /**
     * 本地支付流水号
     */
    private String paymentNo;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 商户订单号，同时作为支付宝 out_trade_no
     */
    private String orderNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 支付渠道，例如 alipay
     */
    private String channel;

    /**
     * 本地支付状态：
     * pending、success、closed、refunded
     */
    private String paymentStatus;

    /**
     * 应付金额
     */
    private BigDecimal amount;

    /**
     * 实际到账金额
     */
    private BigDecimal receiptAmount;

    /**
     * 支付宝交易号
     */
    private String alipayTradeNo;

    /**
     * 支付宝买家ID
     */
    private String buyerId;

    /**
     * 支付宝卖家ID
     */
    private String sellerId;

    /**
     * 支付宝通知ID
     */
    private String notifyId;

    /**
     * 支付宝原始交易状态
     */
    private String tradeStatus;

    /**
     * 支付成功时间
     */
    private LocalDateTime paidTime;

    /**
     * 支付宝通知时间
     */
    private LocalDateTime notifyTime;

    /**
     * 乐观锁版本
     */
    @Version
    private Long version;
}
