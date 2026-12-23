package org.dromara.mall.support;

import cn.hutool.core.util.IdUtil;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 交付流水号生成器。
 */
@Component
public class MallDeliveryNoGenerator {

    private static final DateTimeFormatter DATE_FORMATTER =
        DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * 生成交付流水号。
     */
    public String nextDeliveryNo() {
        return "MD"
            + LocalDate.now().format(DATE_FORMATTER)
            + IdUtil.getSnowflakeNextIdStr();
    }
}
