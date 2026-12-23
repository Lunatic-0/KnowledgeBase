package org.dromara.mall.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.mall.domain.MallProduct;
import org.dromara.mall.domain.vo.MallProductVo;

@Mapper
public interface MallProductMapper
    extends BaseMapperPlus<MallProduct, MallProductVo> {
}
