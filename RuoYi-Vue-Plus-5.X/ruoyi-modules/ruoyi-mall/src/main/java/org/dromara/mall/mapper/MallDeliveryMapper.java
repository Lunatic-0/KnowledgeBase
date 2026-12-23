package org.dromara.mall.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.mall.domain.MallDelivery;
import org.dromara.mall.domain.vo.MallDeliveryVo;

/**
 * 数字资料交付 Mapper。
 */
@Mapper
public interface MallDeliveryMapper
    extends BaseMapperPlus<MallDelivery, MallDeliveryVo> {
}
