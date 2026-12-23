package org.dromara.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.mall.config.MallOrderProperties;
import org.dromara.mall.constant.MallOrderStatus;
import org.dromara.mall.constant.MallProductStatus;
import org.dromara.mall.domain.MallOrder;
import org.dromara.mall.domain.MallProduct;
import org.dromara.mall.domain.bo.MallOrderCreateBo;
import org.dromara.mall.domain.bo.MallOrderQueryBo;
import org.dromara.mall.domain.vo.MallOrderVo;
import org.dromara.mall.mapper.MallOrderMapper;
import org.dromara.mall.mapper.MallProductMapper;
import org.dromara.mall.service.IMallOrderService;
import org.dromara.mall.service.MallOrderNoGenerator;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * 商城订单服务实现。
 */
@Service
@RequiredArgsConstructor
public class MallOrderServiceImpl
    implements IMallOrderService {

    /**
     * 当前仅支持支付宝。
     */
    private static final String ALIPAY = "alipay";

    /**
     * Redis 创建订单锁前缀。
     */
    private static final String LOCK_PREFIX =
        "mall:order:create:";

    private final MallOrderMapper orderMapper;

    private final MallProductMapper productMapper;

    private final MallOrderProperties orderProperties;

    private final MallOrderNoGenerator orderNoGenerator;

    private final RedissonClient redissonClient;

    private final TransactionTemplate transactionTemplate;

    /**
     * 创建订单。
     *
     * @param bo 创建订单参数
     * @return 创建后的订单
     */
    @Override
    public MallOrderVo createOrder(
        MallOrderCreateBo bo
    ) {
        validateRequest(bo);

        Long userId = LoginHelper.getUserId();

        /*
         * 锁粒度为用户ID和客户端请求ID。
         *
         * 同一用户不同购买请求不会互相阻塞；
         * 相同请求重复提交时，只允许一个请求创建订单。
         */
        String lockKey = LOCK_PREFIX
            + userId
            + ":"
            + bo.getRequestId();

        RLock lock =
            redissonClient.getLock(lockKey);

        if (!lock.tryLock()) {
            MallOrderVo existing =
                queryByRequestId(
                    userId,
                    bo.getRequestId()
                );

            if (existing != null) {
                return existing;
            }

            throw new ServiceException(
                "订单正在创建，请勿重复提交"
            );
        }

        try {
            /*
             * TransactionTemplate.execute 返回时，
             * 数据库事务已经提交。
             *
             * 因此可以在 finally 中安全释放 Redis 锁。
             */
            MallOrderVo result =
                transactionTemplate.execute(
                    status -> createInTransaction(
                        bo,
                        userId
                    )
                );

            if (result == null) {
                throw new ServiceException(
                    "创建订单失败"
                );
            }

            return result;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 查询当前登录用户的订单列表。
     *
     * @param bo 查询条件
     * @param pageQuery 分页条件
     * @return 当前用户的订单分页列表
     */
    @Override
    public TableDataInfo<MallOrderVo> queryMyOrderPage(
        MallOrderQueryBo bo,
        PageQuery pageQuery
    ) {
        Long userId = LoginHelper.getUserId();

        LambdaQueryWrapper<MallOrder> wrapper =
            Wrappers.lambdaQuery();

        /*
         * 必须限制当前登录用户，不能接受前端传入的 userId。
         * 租户插件还会自动附加 tenant_id 条件。
         */
        wrapper.eq(
            MallOrder::getUserId,
            userId
        );

        if (bo != null) {
            appendOrderStatusCondition(
                wrapper,
                bo.getOrderStatus()
            );

            appendKeywordCondition(
                wrapper,
                bo.getKeyword()
            );
        }

        wrapper.orderByDesc(
            MallOrder::getCreateTime
        );

        Page<MallOrderVo> page =
            orderMapper.selectVoPage(
                pageQuery.build(),
                wrapper
            );

        return TableDataInfo.build(page);
    }

    /**
     * 查询当前登录用户的订单详情。
     *
     * @param orderNo 商户订单号
     * @return 订单详情
     */
    @Override
    public MallOrderVo queryMyOrderDetail(
        String orderNo
    ) {
        if (orderNo == null
            || orderNo.isBlank()) {
            throw new ServiceException(
                "订单号不能为空"
            );
        }

        Long userId = LoginHelper.getUserId();

        LambdaQueryWrapper<MallOrder> wrapper =
            Wrappers.lambdaQuery();

        wrapper
            .eq(
                MallOrder::getOrderNo,
                orderNo.trim()
            )
            .eq(
                MallOrder::getUserId,
                userId
            )
            .last("limit 1");

        /*
         * 使用 selectVoList 兼容当前 BaseMapperPlus 版本，
         * 避免某些版本没有 selectVoOne。
         */
        MallOrderVo order =
            orderMapper.selectVoList(wrapper)
                .stream()
                .findFirst()
                .orElse(null);

        if (order == null) {
            throw new ServiceException(
                "订单不存在"
            );
        }

        return order;
    }

    /**
     * 在数据库事务中创建订单。
     */
    private MallOrderVo createInTransaction(
        MallOrderCreateBo bo,
        Long userId
    ) {
        /*
         * Redis 锁只能减少并发请求。
         * 数据库唯一索引才是 requestId 幂等性的最终保障。
         */
        MallOrderVo existing =
            queryByRequestId(
                userId,
                bo.getRequestId()
            );

        if (existing != null) {
            return existing;
        }

        /*
         * 必须重新从数据库读取商品。
         * 禁止使用前端传入的标题、价格、资料ID或商品状态。
         */
        MallProduct product =
            productMapper.selectById(
                bo.getProductId()
            );

        validateProduct(product);

        LocalDateTime now = LocalDateTime.now();

        MallOrder order = new MallOrder();

        /*
         * 基础订单信息。
         */
        order.setOrderNo(
            orderNoGenerator.nextOrderNo()
        );
        order.setRequestId(
            bo.getRequestId()
        );
        order.setUserId(userId);
        order.setUsername(
            LoginHelper.getUsername()
        );

        /*
         * 商品关联信息。
         */
        order.setProductId(
            product.getId()
        );
        order.setMaterialId(
            product.getMaterialId()
        );

        /*
         * 保存商品快照。
         *
         * 商品后续改名、改价或下架，
         * 不会影响已经创建的订单。
         */
        order.setProductTitle(
            product.getTitle()
        );
        order.setProductType(
            product.getProductType()
        );
        order.setProductSubject(
            product.getSubject()
        );
        order.setProductPrice(
            product.getPrice()
        );

        /*
         * 应付金额只能使用服务器数据库中的商品价格。
         */
        order.setPayableAmount(
            product.getPrice()
        );
        order.setPaidAmount(null);

        /*
         * MallOrder 对应数据库字段 payment_channel，
         * Java 属性为 paymentChannel。
         */
        order.setPaymentChannel(
            bo.getPaymentChannel()
        );
        order.setOrderStatus(
            MallOrderStatus.PENDING
        );

        /*
         * 订单过期时间由后端配置决定，默认30分钟。
         */
        order.setExpireTime(
            now.plusMinutes(
                orderProperties.getExpireMinutes()
            )
        );

        order.setVersion(0L);

        try {
            int rows = orderMapper.insert(order);

            if (rows != 1) {
                throw new ServiceException(
                    "创建订单失败"
                );
            }
        } catch (DuplicateKeyException exception) {
            /*
             * 即使 Redis 锁失效，数据库唯一索引仍然会阻止
             * 相同用户和相同 requestId 创建重复订单。
             */
            MallOrderVo duplicate =
                queryByRequestId(
                    userId,
                    bo.getRequestId()
                );

            if (duplicate != null) {
                return duplicate;
            }

            /*
             * 如果无法按 requestId 查到订单，
             * 可能是极低概率的 orderNo 唯一索引冲突。
             */
            throw new ServiceException(
                "订单号冲突，请重新提交"
            );
        }

        MallOrderVo created =
            orderMapper.selectVoById(
                order.getId()
            );

        if (created == null) {
            throw new ServiceException(
                "订单创建成功，但读取订单失败"
            );
        }

        return created;
    }

    /**
     * 根据用户ID和请求ID查询已有订单。
     */
    private MallOrderVo queryByRequestId(
        Long userId,
        String requestId
    ) {
        LambdaQueryWrapper<MallOrder> wrapper =
            Wrappers.lambdaQuery();

        wrapper
            .eq(
                MallOrder::getUserId,
                userId
            )
            .eq(
                MallOrder::getRequestId,
                requestId
            )
            .last("limit 1");

        return orderMapper
            .selectVoList(wrapper)
            .stream()
            .findFirst()
            .orElse(null);
    }

    /**
     * 添加订单状态查询条件。
     */
    private void appendOrderStatusCondition(
        LambdaQueryWrapper<MallOrder> wrapper,
        String orderStatus
    ) {
        if (orderStatus == null
            || orderStatus.isBlank()) {
            return;
        }

        String normalizedStatus =
            orderStatus
                .trim()
                .toLowerCase(Locale.ROOT);

        validateOrderStatus(normalizedStatus);

        wrapper.eq(
            MallOrder::getOrderStatus,
            normalizedStatus
        );
    }

    /**
     * 添加商品标题关键字查询条件。
     */
    private void appendKeywordCondition(
        LambdaQueryWrapper<MallOrder> wrapper,
        String keyword
    ) {
        if (keyword == null
            || keyword.isBlank()) {
            return;
        }

        wrapper.like(
            MallOrder::getProductTitle,
            keyword.trim()
        );
    }

    /**
     * 校验订单状态查询条件。
     */
    private void validateOrderStatus(
        String orderStatus
    ) {
        boolean valid =
            MallOrderStatus.PENDING.equals(
                orderStatus
            )
                || MallOrderStatus.PAID.equals(
                orderStatus
            )
                || MallOrderStatus.DELIVERED.equals(
                orderStatus
            )
                || MallOrderStatus.CLOSED.equals(
                orderStatus
            )
                || MallOrderStatus.REFUNDED.equals(
                orderStatus
            );

        if (!valid) {
            throw new ServiceException(
                "订单状态不正确"
            );
        }
    }

    /**
     * 校验并规范创建订单请求。
     */
    private void validateRequest(
        MallOrderCreateBo bo
    ) {
        if (bo == null) {
            throw new ServiceException(
                "创建订单参数不能为空"
            );
        }

        if (bo.getProductId() == null) {
            throw new ServiceException(
                "商品ID不能为空"
            );
        }

        String requestId = bo.getRequestId();

        if (requestId == null
            || requestId.isBlank()) {
            throw new ServiceException(
                "请求标识不能为空"
            );
        }

        requestId = requestId.trim();

        if (requestId.length() > 64) {
            throw new ServiceException(
                "请求标识不能超过64个字符"
            );
        }

        bo.setRequestId(requestId);

        /*
         * 前端不传支付渠道时，默认使用支付宝。
         */
        String paymentChannel =
            bo.getPaymentChannel();

        if (paymentChannel == null
            || paymentChannel.isBlank()) {
            paymentChannel = ALIPAY;
        } else {
            paymentChannel =
                paymentChannel
                    .trim()
                    .toLowerCase(Locale.ROOT);
        }

        if (!ALIPAY.equals(paymentChannel)) {
            throw new ServiceException(
                "当前仅支持支付宝支付"
            );
        }

        /*
         * 将规范化后的支付渠道写回 BO。
         */
        bo.setPaymentChannel(
            paymentChannel
        );
    }

    /**
     * 校验商品是否允许购买。
     */
    private void validateProduct(
        MallProduct product
    ) {
        if (product == null) {
            throw new ServiceException(
                "商品不存在"
            );
        }

        if (!MallProductStatus.ONLINE.equals(
            product.getProductStatus()
        )) {
            throw new ServiceException(
                "商品已下架"
            );
        }

        if (product.getPrice() == null
            || product.getPrice().compareTo(
            BigDecimal.ZERO
        ) <= 0) {
            throw new ServiceException(
                "商品价格异常"
            );
        }

        if (product.getMaterialId() == null) {
            throw new ServiceException(
                "商品未关联可交付资料"
            );
        }

        if (product.getTitle() == null
            || product.getTitle().isBlank()) {
            throw new ServiceException(
                "商品标题为空"
            );
        }

        if (product.getProductType() == null
            || product.getProductType().isBlank()) {
            throw new ServiceException(
                "商品类型为空"
            );
        }

        if (product.getSubject() == null
            || product.getSubject().isBlank()) {
            throw new ServiceException(
                "商品科目为空"
            );
        }
    }
}
