package org.dromara.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.mall.constant.MallDeliveryStatus;
import org.dromara.mall.constant.MallOrderStatus;
import org.dromara.mall.domain.MallDelivery;
import org.dromara.mall.domain.MallOrder;
import org.dromara.mall.domain.vo.MallDeliveryVo;
import org.dromara.mall.mapper.MallDeliveryMapper;
import org.dromara.mall.service.IMallDeliveryService;
import org.dromara.mall.support.MallDeliveryNoGenerator;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 数字资料交付服务实现。
 */
@Service
@RequiredArgsConstructor
public class MallDeliveryServiceImpl
    implements IMallDeliveryService {

    private final MallDeliveryMapper deliveryMapper;

    private final MallDeliveryNoGenerator deliveryNoGenerator;

    /**
     * 为已支付订单执行幂等交付。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MallDeliveryVo deliverPaidOrder(
        MallOrder order
    ) {
        validatePaidOrder(order);

        /*
         * 首先按订单查询，防止重复回调重复交付。
         */
        MallDeliveryVo existing =
            queryByOrderId(order.getId());

        if (existing != null) {
            return existing;
        }

        MallDelivery delivery = new MallDelivery();

        delivery.setDeliveryNo(
            deliveryNoGenerator.nextDeliveryNo()
        );
        delivery.setOrderId(order.getId());
        delivery.setOrderNo(order.getOrderNo());
        delivery.setUserId(order.getUserId());
        delivery.setMaterialId(
            order.getMaterialId()
        );
        delivery.setProductTitle(
            order.getProductTitle()
        );
        delivery.setDeliveryStatus(
            MallDeliveryStatus.DELIVERED
        );
        delivery.setDeliveredTime(
            LocalDateTime.now()
        );
        delivery.setFailureReason(null);
        delivery.setVersion(0L);
        delivery.setDelFlag(0L);

        try {
            int rows = deliveryMapper.insert(
                delivery
            );

            if (rows != 1) {
                throw new ServiceException(
                    "创建资料交付记录失败"
                );
            }
        } catch (DuplicateKeyException exception) {
            /*
             * 数据库唯一索引是重复回调下的最终幂等保障。
             */
            MallDeliveryVo duplicate =
                queryByOrderId(order.getId());

            if (duplicate != null) {
                return duplicate;
            }

            throw new ServiceException(
                "交付流水号冲突，请重新处理"
            );
        }

        MallDeliveryVo result =
            deliveryMapper.selectVoById(
                delivery.getId()
            );

        if (result == null) {
            throw new ServiceException(
                "交付成功，但读取交付记录失败"
            );
        }

        return result;
    }

    /**
     * 查询当前用户已获得的资料。
     */
    @Override
    public TableDataInfo<MallDeliveryVo>
    queryMyDeliveryPage(
        PageQuery pageQuery
    ) {

        Long userId = LoginHelper.getUserId();

        LambdaQueryWrapper<MallDelivery> wrapper =
            Wrappers.lambdaQuery();

        wrapper
            .eq(
                MallDelivery::getUserId,
                userId
            )
            .eq(
                MallDelivery::getDeliveryStatus,
                MallDeliveryStatus.DELIVERED
            )
            .orderByDesc(
                MallDelivery::getDeliveredTime
            );

        Page<MallDeliveryVo> page =
            deliveryMapper.selectVoPage(
                pageQuery.build(),
                wrapper
            );

        return TableDataInfo.build(page);
    }

    /**
     * 按订单查询当前用户的交付详情。
     */
    @Override
    public MallDeliveryVo queryMyDelivery(
        String orderNo
    ) {
        if (orderNo == null
            || orderNo.isBlank()) {
            throw new ServiceException(
                "订单号不能为空"
            );
        }

        Long userId = LoginHelper.getUserId();

        LambdaQueryWrapper<MallDelivery> wrapper =
            Wrappers.lambdaQuery();

        wrapper
            .eq(
                MallDelivery::getOrderNo,
                orderNo.trim()
            )
            .eq(
                MallDelivery::getUserId,
                userId
            )
            .last("limit 1");

        MallDeliveryVo delivery =
            deliveryMapper.selectVoList(wrapper)
                .stream()
                .findFirst()
                .orElse(null);

        if (delivery == null) {
            throw new ServiceException(
                "资料尚未交付"
            );
        }

        return delivery;
    }

    /**
     * 判断当前用户是否拥有资料访问权限。
     */
    @Override
    public boolean hasMaterialAccess(
        Long materialId
    ) {
        if (materialId == null) {
            return false;
        }

        Long userId = LoginHelper.getUserId();

        LambdaQueryWrapper<MallDelivery> wrapper =
            Wrappers.lambdaQuery();

        wrapper
            .eq(
                MallDelivery::getUserId,
                userId
            )
            .eq(
                MallDelivery::getMaterialId,
                materialId
            )
            .eq(
                MallDelivery::getDeliveryStatus,
                MallDeliveryStatus.DELIVERED
            )
            .last("limit 1");

        return deliveryMapper.selectCount(
            wrapper
        ) > 0;
    }

    /**
     * 根据订单ID查询已有交付记录。
     *
     * 此方法用于内部支付处理，不依赖当前登录用户。
     */
    private MallDeliveryVo queryByOrderId(
        Long orderId
    ) {
        LambdaQueryWrapper<MallDelivery> wrapper =
            Wrappers.lambdaQuery();

        wrapper
            .eq(
                MallDelivery::getOrderId,
                orderId
            )
            .last("limit 1");

        return deliveryMapper.selectVoList(
                wrapper
            )
            .stream()
            .findFirst()
            .orElse(null);
    }

    /**
     * 校验订单是否允许交付。
     */
    private void validatePaidOrder(
        MallOrder order
    ) {
        if (order == null) {
            throw new ServiceException(
                "待交付订单不存在"
            );
        }

        boolean paid =
            MallOrderStatus.PAID.equals(
                order.getOrderStatus()
            )
                || MallOrderStatus.DELIVERED.equals(
                order.getOrderStatus()
            );

        if (!paid) {
            throw new ServiceException(
                "订单尚未支付，不能交付资料"
            );
        }

        if (order.getId() == null
            || order.getOrderNo() == null
            || order.getUserId() == null) {
            throw new ServiceException(
                "订单交付信息不完整"
            );
        }

        if (order.getMaterialId() == null) {
            throw new ServiceException(
                "订单未关联资料"
            );
        }

        if (order.getProductTitle() == null
            || order.getProductTitle().isBlank()) {
            throw new ServiceException(
                "订单商品标题为空"
            );
        }
    }
}
