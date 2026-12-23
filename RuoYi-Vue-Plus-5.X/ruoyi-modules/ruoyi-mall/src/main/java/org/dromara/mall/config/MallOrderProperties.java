package org.dromara.mall.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 商城订单配置。
 */
@Data
@Component
@ConfigurationProperties(prefix = "mall.order")
public class MallOrderProperties {

    /**
     * 待支付订单过期分钟数。
     */
    private int expireMinutes = 30;
}
