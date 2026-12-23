package org.dromara.mall.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 商城数字资料交付记录。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mall_delivery")
public class MallDelivery extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键。
     */
    @TableId
    private Long id;

    /**
     * 交付流水号。
     */
    private String deliveryNo;

    /**
     * 订单ID。
     */
    private Long orderId;

    /**
     * 商户订单号。
     */
    private String orderNo;

    /**
     * 购买用户ID。
     */
    private Long userId;

    /**
     * 资料ID。
     */
    private Long materialId;

    /**
     * 商品标题快照。
     */
    private String productTitle;

    /**
     * 交付状态。
     */
    private String deliveryStatus;

    /**
     * 交付时间。
     */
    private LocalDateTime deliveredTime;

    /**
     * 失败原因。
     */
    private String failureReason;

    /**
     * 乐观锁版本。
     */
    @Version
    private Long version;

    /**
     * 删除标志。
     */
    @TableLogic
    private Long delFlag;
}
