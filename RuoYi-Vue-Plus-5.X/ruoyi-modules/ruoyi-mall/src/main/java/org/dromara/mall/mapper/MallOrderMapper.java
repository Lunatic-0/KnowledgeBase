package org.dromara.mall.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.mall.domain.MallOrder;
import org.dromara.mall.domain.vo.MallOrderVo;

/**
 * 商城订单 Mapper
 */
@Mapper
public interface MallOrderMapper
    extends BaseMapperPlus<MallOrder, MallOrderVo> {
}
