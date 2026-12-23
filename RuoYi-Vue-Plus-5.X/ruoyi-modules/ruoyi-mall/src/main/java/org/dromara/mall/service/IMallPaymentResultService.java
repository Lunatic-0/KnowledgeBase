package org.dromara.mall.service;

import org.dromara.mall.domain.dto.MallPaymentResult;

/**
 * 支付查询结果统一处理服务。
 */
public interface IMallPaymentResultService {

    /**
     * 处理支付宝主动查询结果。
     */
    void processResult(
        MallPaymentResult result
    );
}
