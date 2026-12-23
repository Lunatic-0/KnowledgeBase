package org.dromara.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.mall.constant.MallProductStatus;
import org.dromara.mall.domain.MallProduct;
import org.dromara.mall.domain.bo.MallProductBo;
import org.dromara.mall.domain.bo.MallProductQueryBo;
import org.dromara.mall.domain.bo.MallProductStatusBo;
import org.dromara.mall.domain.vo.MallProductVo;
import org.dromara.mall.mapper.MallProductMapper;
import org.dromara.mall.service.IMallProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * 商城商品 Service 实现。
 */
@Service
@RequiredArgsConstructor
public class MallProductServiceImpl
    implements IMallProductService {

    private static final Set<String> PRODUCT_TYPES =
        Set.of("PDF", "VIDEO", "NOTE");

    private final MallProductMapper baseMapper;

    @Override
    public TableDataInfo<MallProductVo> queryOnlinePage(
        MallProductQueryBo bo,
        PageQuery pageQuery
    ) {
        LambdaQueryWrapper<MallProduct> wrapper =
            buildQueryWrapper(bo, false);

        Page<MallProductVo> result =
            baseMapper.selectVoPage(pageQuery.build(), wrapper);

        return TableDataInfo.build(result);
    }

    @Override
    public TableDataInfo<MallProductVo> queryAdminPage(
        MallProductQueryBo bo,
        PageQuery pageQuery
    ) {
        LambdaQueryWrapper<MallProduct> wrapper =
            buildQueryWrapper(bo, true);

        Page<MallProductVo> result =
            baseMapper.selectVoPage(pageQuery.build(), wrapper);

        return TableDataInfo.build(result);
    }

    @Override
    public MallProductVo queryOnlineById(Long id) {
        LambdaQueryWrapper<MallProduct> wrapper =
            Wrappers.lambdaQuery();

        wrapper.eq(MallProduct::getId, id)
            .eq(
                MallProduct::getProductStatus,
                MallProductStatus.ONLINE
            );

        MallProductVo result =
            baseMapper.selectVoOne(wrapper);

        if (result == null) {
            throw new ServiceException("商品不存在或已下架");
        }

        return result;
    }

    @Override
    public MallProductVo queryAdminById(Long id) {
        MallProductVo result = baseMapper.selectVoById(id);

        if (result == null) {
            throw new ServiceException("商品不存在");
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(MallProductBo bo) {
        validateProduct(bo);

        MallProduct product =
            MapstructUtils.convert(bo, MallProduct.class);

        if (product == null) {
            throw new ServiceException("商品参数转换失败");
        }

        product.setSalesCount(0L);

        if (StringUtils.isBlank(product.getProductStatus())) {
            product.setProductStatus(MallProductStatus.OFFLINE);
        }

        if (product.getHot() == null) {
            product.setHot(false);
        }

        if (product.getNewProduct() == null) {
            product.setNewProduct(false);
        }

        if (product.getSort() == null) {
            product.setSort(0);
        }

        boolean inserted = baseMapper.insert(product) > 0;

        if (inserted) {
            bo.setId(product.getId());
        }

        return inserted;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(MallProductBo bo) {
        validateProduct(bo);

        MallProduct existing =
            baseMapper.selectById(bo.getId());

        if (existing == null) {
            throw new ServiceException("商品不存在");
        }

        MallProduct product =
            MapstructUtils.convert(bo, MallProduct.class);

        if (product == null) {
            throw new ServiceException("商品参数转换失败");
        }

        /*
         * 销量不能由商品编辑接口修改。
         */
        product.setSalesCount(null);

        return baseMapper.updateById(product) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean changeStatus(MallProductStatusBo bo) {
        validateStatus(bo.getProductStatus());

        MallProduct existing =
            baseMapper.selectById(bo.getId());

        if (existing == null) {
            throw new ServiceException("商品不存在");
        }

        MallProduct update = new MallProduct();
        update.setId(bo.getId());
        update.setProductStatus(bo.getProductStatus());

        return baseMapper.updateById(update) > 0;
    }

    private LambdaQueryWrapper<MallProduct> buildQueryWrapper(
        MallProductQueryBo bo,
        boolean admin
    ) {
        LambdaQueryWrapper<MallProduct> wrapper =
            Wrappers.lambdaQuery();

        wrapper.like(
            StringUtils.isNotBlank(bo.getKeyword()),
            MallProduct::getTitle,
            bo.getKeyword()
        );

        wrapper.eq(
            StringUtils.isNotBlank(bo.getProductType()),
            MallProduct::getProductType,
            bo.getProductType()
        );

        wrapper.eq(
            StringUtils.isNotBlank(bo.getSubject()),
            MallProduct::getSubject,
            bo.getSubject()
        );

        if (admin) {
            wrapper.eq(
                StringUtils.isNotBlank(bo.getProductStatus()),
                MallProduct::getProductStatus,
                bo.getProductStatus()
            );
        } else {
            wrapper.eq(
                MallProduct::getProductStatus,
                MallProductStatus.ONLINE
            );
        }

        applySort(wrapper, bo.getSortBy());

        return wrapper;
    }

    private void applySort(
        LambdaQueryWrapper<MallProduct> wrapper,
        String sortBy
    ) {
        if ("price_asc".equals(sortBy)) {
            wrapper.orderByAsc(MallProduct::getPrice);
            return;
        }

        if ("price_desc".equals(sortBy)) {
            wrapper.orderByDesc(MallProduct::getPrice);
            return;
        }

        if ("sales_desc".equals(sortBy)) {
            wrapper.orderByDesc(MallProduct::getSalesCount);
            return;
        }

        if ("newest".equals(sortBy)) {
            wrapper.orderByDesc(MallProduct::getCreateTime);
            return;
        }

        wrapper.orderByAsc(MallProduct::getSort)
            .orderByDesc(MallProduct::getCreateTime)
            .orderByDesc(MallProduct::getId);
    }

    private void validateProduct(MallProductBo bo) {
        if (!PRODUCT_TYPES.contains(bo.getProductType())) {
            throw new ServiceException(
                "商品类型必须为 PDF、VIDEO 或 NOTE"
            );
        }

        if (StringUtils.isNotBlank(bo.getProductStatus())) {
            validateStatus(bo.getProductStatus());
        }
    }

    private void validateStatus(String status) {
        if (!MallProductStatus.ONLINE.equals(status)
            && !MallProductStatus.OFFLINE.equals(status)) {
            throw new ServiceException(
                "商品状态必须为 online 或 offline"
            );
        }
    }
}
