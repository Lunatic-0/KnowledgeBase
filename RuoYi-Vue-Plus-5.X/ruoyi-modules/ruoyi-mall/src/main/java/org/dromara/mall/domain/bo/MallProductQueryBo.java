package org.dromara.mall.domain.bo;

import lombok.Data;

/**
 * 商城商品查询条件。
 */
@Data
public class MallProductQueryBo {

    /**
     * 标题关键字。
     */
    private String keyword;

    /**
     * 商品类型：PDF/VIDEO/NOTE。
     */
    private String productType;

    /**
     * 所属科目。
     */
    private String subject;

    /**
     * 商品状态，仅管理端使用。
     */
    private String productStatus;

    /**
     * 排序方式：
     * default/price_asc/price_desc/sales_desc/newest。
     */
    private String sortBy;
}
