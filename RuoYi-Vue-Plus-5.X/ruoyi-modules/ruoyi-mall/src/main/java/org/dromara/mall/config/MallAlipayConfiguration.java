package org.dromara.mall.config;

import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 支付宝客户端配置
 */
@Configuration
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "mall.alipay",
    name = "enabled",
    havingValue = "true"
)
public class MallAlipayConfiguration {

    private final MallAlipayProperties properties;

    @Bean
    public AlipayClient alipayClient() {
        String privateKey = PemKeyReader.readKey(
            properties.getPrivateKeyPath()
        );

        String alipayPublicKey = PemKeyReader.readKey(
            properties.getAlipayPublicKeyPath()
        );

        if (privateKey == null || privateKey.isBlank()) {
            throw new ServiceException(
                "支付宝应用私钥不能为空"
            );
        }

        if (alipayPublicKey == null
            || alipayPublicKey.isBlank()) {
            throw new ServiceException(
                "支付宝公钥不能为空"
            );
        }

        return new DefaultAlipayClient(
            properties.getGatewayUrl(),
            properties.getAppId(),
            privateKey,
            properties.getFormat(),
            properties.getCharset(),
            alipayPublicKey,
            properties.getSignType()
        );
    }
}
