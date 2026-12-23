package org.dromara.mall.service;

import cn.hutool.core.util.IdUtil;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 商户订单号生成器。
 */
@Component
public class MallOrderNoGenerator {

    private static final DateTimeFormatter DATE_FORMATTER =
        DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * 格式：
     * MO + yyyyMMdd + 雪花ID
     */
    public String nextOrderNo() {
        return "MO"
            + LocalDate.now().format(DATE_FORMATTER)
            + IdUtil.getSnowflakeNextIdStr();
    }
}
