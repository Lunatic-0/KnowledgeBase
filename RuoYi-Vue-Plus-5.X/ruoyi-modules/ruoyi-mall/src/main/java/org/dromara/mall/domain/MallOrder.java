package org.dromara.mall.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商城订单实体。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mall_order")
public class MallOrder extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /**
     * 商户订单号。
     */
    private String orderNo;

    /**
     * 客户端请求唯一标识
     */
    private String requestId;

    private Long userId;

    private String username;

    private Long productId;

    private Long materialId;



    /**
     * 商品快照。
     */
    private String productTitle;

    private String productType;

    private String productSubject;

    private BigDecimal productPrice;

    /**
     * 应付金额。
     */
    private BigDecimal payableAmount;

    /**
     * 实付金额。
     */
    private BigDecimal paidAmount;

    private String paymentChannel;

    private String orderStatus;

    private LocalDateTime expireTime;

    private LocalDateTime paidTime;

    private LocalDateTime deliveredTime;

    private LocalDateTime closedTime;

    /**
     * 乐观锁版本。
     */
    @Version
    private Long version;

    @TableLogic
    private Long delFlag;
}
