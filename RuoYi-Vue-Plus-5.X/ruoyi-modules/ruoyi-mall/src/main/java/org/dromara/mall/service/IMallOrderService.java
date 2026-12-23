package org.dromara.mall.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.mall.domain.bo.MallOrderCreateBo;
import org.dromara.mall.domain.bo.MallOrderQueryBo;
import org.dromara.mall.domain.vo.MallOrderVo;

/**
 * 商城订单服务。
 */
public interface IMallOrderService {

    /**
     * 创建订单。
     */
    MallOrderVo createOrder(MallOrderCreateBo bo);

    /**
     * 查询当前用户的订单列表。
     */
    TableDataInfo<MallOrderVo> queryMyOrderPage(
        MallOrderQueryBo bo,
        PageQuery pageQuery
    );

    /**
     * 查询当前用户的订单详情。
     */
    MallOrderVo queryMyOrderDetail(String orderNo);
}
