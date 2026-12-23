package org.dromara.mall.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.mall.domain.MallOrder;
import org.dromara.mall.domain.vo.MallDeliveryVo;

/**
 * 数字资料交付服务。
 */
public interface IMallDeliveryService {

    /**
     * 为已支付订单执行幂等交付。
     *
     * 该方法供支付结果处理器调用，
     * 不能直接暴露给前端。
     */
    MallDeliveryVo deliverPaidOrder(
        MallOrder order
    );

    /**
     * 查询当前用户的已购资料。
     */
    TableDataInfo<MallDeliveryVo> queryMyDeliveryPage(
        PageQuery pageQuery
    );

    /**
     * 按订单号查询当前用户的交付详情。
     */
    MallDeliveryVo queryMyDelivery(
        String orderNo
    );

    /**
     * 判断当前用户是否拥有指定资料。
     */
    boolean hasMaterialAccess(
        Long materialId
    );
}
