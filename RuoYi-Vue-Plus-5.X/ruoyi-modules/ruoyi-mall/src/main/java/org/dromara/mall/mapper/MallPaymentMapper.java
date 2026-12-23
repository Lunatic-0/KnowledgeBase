package org.dromara.mall.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.mall.domain.MallPayment;
import org.dromara.mall.domain.vo.MallPaymentStatusVo;

/**
 * 商城支付流水 Mapper
 */
@Mapper
public interface MallPaymentMapper
    extends BaseMapperPlus<MallPayment, MallPaymentStatusVo> {
}
