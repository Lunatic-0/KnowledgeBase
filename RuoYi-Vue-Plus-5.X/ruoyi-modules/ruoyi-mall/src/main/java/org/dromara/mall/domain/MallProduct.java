package org.dromara.mall.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 商城商品实体。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mall_product")
public class MallProduct extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 商品ID。
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 商品标题。
     */
    private String title;

    /**
     * 商品类型：PDF/VIDEO/NOTE。
     */
    private String productType;

    /**
     * 所属科目。
     */
    private String subject;

    /**
     * 销售价格。
     */
    private BigDecimal price;

    /**
     * 商品介绍。
     */
    private String description;

    /**
     * 封面地址。
     */
    private String coverUrl;

    /**
     * 试读地址。
     */
    private String trialUrl;

    /**
     * 关联资料ID。
     */
    private Long materialId;

    /**
     * 销量。
     */
    private Long salesCount;

    /**
     * 商品状态。
     */
    private String productStatus;

    /**
     * 是否热门。
     */
    @TableField("is_hot")
    private Boolean hot;

    /**
     * 是否新品。
     */
    @TableField("is_new")
    private Boolean newProduct;

    /**
     * 显示顺序。
     */
    private Integer sort;

    /**
     * 删除标志。
     */
    @TableLogic
    private Long delFlag;
}
