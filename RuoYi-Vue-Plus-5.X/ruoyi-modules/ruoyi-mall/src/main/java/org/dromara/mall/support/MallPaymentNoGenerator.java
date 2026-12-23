package org.dromara.mall.support;

import cn.hutool.core.util.IdUtil;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 本地支付流水号生成器
 */
@Component
public class MallPaymentNoGenerator {

    private static final DateTimeFormatter DATE_FORMATTER =
        DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * 生成本地支付流水号。
     *
     * 示例：
     * MP202607191234567890123456789
     */
    public String nextPaymentNo() {
        return "MP"
            + LocalDate.now().format(DATE_FORMATTER)
            + IdUtil.getSnowflakeNextIdStr();
    }
}
