package org.dromara.mall.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.mall.domain.MallOrder;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商城订单响应。
 */
@Data
@AutoMapper(target = MallOrder.class)
public class MallOrderVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String orderNo;

    private String requestId;

    private Long productId;

    private Long materialId;

    private String productTitle;

    private String productType;

    private String productSubject;

    private BigDecimal productPrice;

    private BigDecimal payableAmount;

    private BigDecimal paidAmount;

    private String paymentChannel;

    private String orderStatus;

    private LocalDateTime expireTime;

    private LocalDateTime paidTime;

    private LocalDateTime deliveredTime;

    private LocalDateTime closedTime;

    private LocalDateTime createTime;
}
