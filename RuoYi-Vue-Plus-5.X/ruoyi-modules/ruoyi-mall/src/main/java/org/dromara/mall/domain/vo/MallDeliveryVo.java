package org.dromara.mall.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.mall.domain.MallDelivery;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 数字资料交付响应。
 */
@Data
@AutoMapper(target = MallDelivery.class)
public class MallDeliveryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String deliveryNo;

    private Long orderId;

    private String orderNo;

    private Long materialId;

    private String productTitle;

    private String deliveryStatus;

    private LocalDateTime deliveredTime;

    private String failureReason;

    private LocalDateTime createTime;
}
