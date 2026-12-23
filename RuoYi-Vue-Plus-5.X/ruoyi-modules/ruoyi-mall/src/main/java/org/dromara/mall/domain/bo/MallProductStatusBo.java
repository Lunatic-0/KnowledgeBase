package org.dromara.mall.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 商品上下架参数。
 */
@Data
public class MallProductStatusBo {

    @NotNull(message = "商品ID不能为空")
    private Long id;

    /**
     * online/offline。
     */
    @NotBlank(message = "商品状态不能为空")
    private String productStatus;


}
