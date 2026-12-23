package org.dromara.mall.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.mall.domain.bo.MallProductBo;
import org.dromara.mall.domain.bo.MallProductQueryBo;
import org.dromara.mall.domain.bo.MallProductStatusBo;
import org.dromara.mall.domain.vo.MallProductVo;

/**
 * 商城商品 Service。
 */
public interface IMallProductService {

    /**
     * 用户端查询已上架商品。
     */
    TableDataInfo<MallProductVo> queryOnlinePage(
        MallProductQueryBo bo,
        PageQuery pageQuery
    );

    /**
     * 管理端查询商品。
     */
    TableDataInfo<MallProductVo> queryAdminPage(
        MallProductQueryBo bo,
        PageQuery pageQuery
    );

    /**
     * 用户端查询已上架商品详情。
     */
    MallProductVo queryOnlineById(Long id);

    /**
     * 管理端查询商品详情。
     */
    MallProductVo queryAdminById(Long id);

    /**
     * 新增商品。
     */
    Boolean insertByBo(MallProductBo bo);

    /**
     * 编辑商品。
     */
    Boolean updateByBo(MallProductBo bo);

    /**
     * 上下架商品。
     */
    Boolean changeStatus(MallProductStatusBo bo);
}
