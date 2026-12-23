package org.dromara.mall.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 创建商城订单参数
 */
@Data
public class MallOrderCreateBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    /**
     * 客户端请求唯一标识
     */
    @NotBlank(message = "请求标识不能为空")
    @Size(max = 64, message = "请求标识不能超过64个字符")
    private String requestId;

    /**
     * 支付渠道，目前只支持支付宝
     */
    @Size(max = 30, message = "支付渠道不能超过30个字符")
    private String paymentChannel = "alipay";
}
