package org.dromara.mall.domain.bo;

import lombok.Data;

/**
 * 用户订单查询条件。
 */
@Data
public class MallOrderQueryBo {

    /**
     * 订单状态：
     * pending、paid、delivered、closed、refunded
     */
    private String orderStatus;

    /**
     * 商品标题关键字。
     */
    private String keyword;
}
