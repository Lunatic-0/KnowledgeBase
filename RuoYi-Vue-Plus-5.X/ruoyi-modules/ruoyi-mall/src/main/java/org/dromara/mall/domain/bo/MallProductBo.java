package org.dromara.mall.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.mall.domain.MallProduct;

import java.math.BigDecimal;

/**
 * 商城商品新增、编辑参数。
 */
@Data
@AutoMapper(target = MallProduct.class, reverseConvertGenerate = false)
public class MallProductBo {

    /**
     * 编辑时必填。
     */
    @NotNull(
        message = "商品ID不能为空",
        groups = EditGroup.class
    )
    private Long id;

    @NotBlank(
        message = "商品标题不能为空",
        groups = {AddGroup.class, EditGroup.class}
    )
    private String title;

    @NotBlank(
        message = "商品类型不能为空",
        groups = {AddGroup.class, EditGroup.class}
    )
    private String productType;

    @NotBlank(
        message = "所属科目不能为空",
        groups = {AddGroup.class, EditGroup.class}
    )
    private String subject;

    @NotNull(
        message = "商品价格不能为空",
        groups = {AddGroup.class, EditGroup.class}
    )
    @DecimalMin(
        value = "0.01",
        message = "商品价格必须大于0",
        groups = {AddGroup.class, EditGroup.class}
    )
    private BigDecimal price;

    private String description;

    private String coverUrl;

    private String trialUrl;

    /**
     * 对应知识库资料ID。
     */
    @NotNull(
        message = "关联资料ID不能为空",
        groups = {AddGroup.class, EditGroup.class}
    )
    private Long materialId;

    /**
     * online/offline。
     */
    private String productStatus;

    private Boolean hot;

    private Boolean newProduct;

    private Integer sort;
}
