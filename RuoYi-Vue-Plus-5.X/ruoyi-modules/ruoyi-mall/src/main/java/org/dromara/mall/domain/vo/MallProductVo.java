package org.dromara.mall.domain.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.mall.domain.MallProduct;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商城商品响应。
 */
@Data
@AutoMapper(target = MallProduct.class)
public class MallProductVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String title;

    private String productType;

    private String subject;

    private BigDecimal price;

    private String description;

    private String coverUrl;

    private String trialUrl;

    private Long materialId;

    private Long salesCount;

    private String productStatus;

    /**
     * 输出给前端时为 isHot。
     */
    @JsonProperty("isHot")
    private Boolean hot;

    /**
     * 输出给前端时为 isNew。
     */
    @JsonProperty("isNew")
    private Boolean newProduct;

    private Integer sort;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
