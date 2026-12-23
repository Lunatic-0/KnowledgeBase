package org.dromara.mall.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 商城支付宝配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "mall.alipay")
public class MallAlipayProperties {

    private boolean enabled;

    private boolean sandbox = true;

    private String gatewayUrl =
        "https://openapi.alipaydev.com/gateway.do";

    private String appId;

    private String privateKeyPath;

    private String alipayPublicKeyPath;

    private String format = "json";

    private String charset = "UTF-8";

    private String signType = "RSA2";

    private String notifyUrl;

    private String returnUrl;

    private String productCode =
        "FAST_INSTANT_TRADE_PAY";
}
