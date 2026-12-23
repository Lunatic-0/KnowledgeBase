package org.dromara.mall.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.mall.config.MallAlipayProperties;
import org.dromara.mall.constant.MallOrderStatus;
import org.dromara.mall.constant.MallPaymentStatus;
import org.dromara.mall.domain.MallOrder;
import org.dromara.mall.domain.MallPayment;
import org.dromara.mall.domain.dto.MallPaymentResult;
import org.dromara.mall.domain.vo.MallPayPageVo;
import org.dromara.mall.domain.vo.MallPaymentStatusVo;
import org.dromara.mall.mapper.MallOrderMapper;
import org.dromara.mall.mapper.MallPaymentMapper;
import org.dromara.mall.service.IMallPaymentResultService;
import org.dromara.mall.service.IMallPayService;
import org.dromara.mall.support.MallPaymentNoGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 商城支付宝支付服务实现。
 *
 * 演示版本不使用 notify_url，
 * 支付结果通过前端轮询和 alipay.trade.query 确认。
 */
@Service
@RequiredArgsConstructor
public class MallPayServiceImpl
    implements IMallPayService {

    /**
     * 本地支付渠道。
     */
    private static final String CHANNEL_ALIPAY =
        "alipay";

    /**
     * 支付宝交易不存在。
     *
     * 用户还没有真正提交支付宝支付页面时，
     * 主动查询可能返回该错误码。
     */
    private static final String ALIPAY_TRADE_NOT_EXIST =
        "ACQ.TRADE_NOT_EXIST";

    /**
     * 支付宝支付成功状态。
     *
     * 用于修复本地流水已经成功，
     * 但交付尚未完成的情况。
     */
    private static final String ALIPAY_TRADE_SUCCESS =
        "TRADE_SUCCESS";

    private final MallOrderMapper orderMapper;

    private final MallPaymentMapper paymentMapper;

    private final MallPaymentNoGenerator
        paymentNoGenerator;

    private final MallAlipayProperties
        alipayProperties;

    private final AlipayClient alipayClient;

    private final TransactionTemplate
        transactionTemplate;

    /**
     * 统一支付结果处理器。
     */
    private final IMallPaymentResultService
        paymentResultService;

    /**
     * 创建支付宝电脑网站支付页面。
     *
     * @param orderNo 商户订单号
     * @return 支付页面表单
     */
    @Override
    public MallPayPageVo createAlipayPage(
        String orderNo
    ) {
        checkAlipayEnabled();

        Long userId = LoginHelper.getUserId();

        /*
         * 本地订单校验和支付流水创建放入事务。
         * 支付宝网络请求不应占用数据库事务。
         */
        PaymentContext context =
            transactionTemplate.execute(
                status -> preparePayment(
                    orderNo,
                    userId
                )
            );

        if (context == null) {
            throw new ServiceException(
                "创建支付流水失败"
            );
        }

        /*
         * 过期订单已经在上面的事务中提交关闭。
         * 事务结束后再抛出异常，不会回滚关闭状态。
         */
        if (context.expired()) {
            throw new ServiceException(
                "订单已超过支付时间"
            );
        }

        MallOrder order = context.order();
        MallPayment payment = context.payment();

        if (payment == null) {
            throw new ServiceException(
                "支付流水不存在"
            );
        }

        BigDecimal payableAmount =
            order.getPayableAmount();

        if (payableAmount == null
            || payableAmount.compareTo(
            BigDecimal.ZERO
        ) <= 0) {
            throw new ServiceException(
                "订单支付金额不正确"
            );
        }

        String productTitle =
            order.getProductTitle();

        if (StrUtil.isBlank(productTitle)) {
            throw new ServiceException(
                "订单商品标题为空"
            );
        }

        AlipayTradePagePayRequest request =
            new AlipayTradePagePayRequest();

        /*
         * return_url 只负责支付完成后的页面跳转。
         * 不能将 return_url 作为支付成功依据。
         */
        if (StrUtil.isNotBlank(
            alipayProperties.getReturnUrl()
        )) {
            request.setReturnUrl(
                alipayProperties.getReturnUrl()
            );
        }

        /*
         * 演示项目不配置 notify_url。
         *
         * 不调用：
         * request.setNotifyUrl(...)
         */

        AlipayTradePagePayModel model =
            new AlipayTradePagePayModel();

        /*
         * 商户订单号使用本地 orderNo。
         * 支付金额只读取后端订单快照。
         */
        model.setOutTradeNo(
            order.getOrderNo()
        );
        model.setProductCode(
            alipayProperties.getProductCode()
        );
        model.setTotalAmount(
            payableAmount.toPlainString()
        );
        model.setSubject(productTitle);
        model.setTimeoutExpress(
            buildTimeoutExpress(
                order.getExpireTime()
            )
        );

        request.setBizModel(model);

        try {
            AlipayTradePagePayResponse response =
                alipayClient.pageExecute(
                    request,
                    "POST"
                );

            if (!response.isSuccess()
                || StrUtil.isBlank(
                response.getBody()
            )) {

                String errorMessage =
                    StrUtil.blankToDefault(
                        response.getSubMsg(),
                        response.getMsg()
                    );

                throw new ServiceException(
                    "支付宝支付页面创建失败："
                        + errorMessage
                );
            }

            MallPayPageVo result =
                new MallPayPageVo();

            result.setOrderNo(
                order.getOrderNo()
            );
            result.setPaymentNo(
                payment.getPaymentNo()
            );
            result.setPaymentStatus(
                payment.getPaymentStatus()
            );
            result.setPayForm(
                response.getBody()
            );

            return result;
        } catch (AlipayApiException exception) {
            throw new ServiceException(
                "调用支付宝支付接口失败："
                    + exception.getMessage()
            );
        }
    }

    /**
     * 主动查询支付宝交易，并通过统一处理器
     * 同步支付、订单和资料交付状态。
     *
     * @param orderNo 商户订单号
     * @return 最新支付状态
     */
    @Override
    public MallPaymentStatusVo queryPayment(
        String orderNo
    ) {
        checkAlipayEnabled();

        Long userId = LoginHelper.getUserId();

        MallOrder order = selectUserOrder(
            orderNo,
            userId
        );

        MallPayment payment = selectPayment(
            order.getId()
        );

        /*
         * 支付流水成功且订单已经交付，
         * 表示整个展示流程已经完成，可以直接返回。
         */
        if (MallPaymentStatus.SUCCESS.equals(
            payment.getPaymentStatus()
        ) && MallOrderStatus.DELIVERED.equals(
            order.getOrderStatus()
        )) {
            return buildStatusVo(
                order,
                payment
            );
        }

        /*
         * 兼容旧数据：
         *
         * 如果支付流水已经 success，
         * 但订单仍然只是 paid 或 pending，
         * 说明之前的支付逻辑没有完成自动交付。
         *
         * 此时直接使用本地可信数据补做交付，
         * 不需要再次请求支付宝。
         */
        if (MallPaymentStatus.SUCCESS.equals(
            payment.getPaymentStatus()
        )) {
            MallPaymentResult localResult =
                MallPaymentResult.builder()
                    .orderNo(
                        order.getOrderNo()
                    )
                    .alipayTradeNo(
                        payment.getAlipayTradeNo()
                    )
                    .tradeStatus(
                        StrUtil.blankToDefault(
                            payment.getTradeStatus(),
                            ALIPAY_TRADE_SUCCESS
                        )
                    )
                    .totalAmount(
                        payment.getAmount()
                    )
                    .receiptAmount(
                        payment.getReceiptAmount()
                    )
                    .buyerId(
                        payment.getBuyerId()
                    )
                    .build();

            paymentResultService.processResult(
                localResult
            );

            return queryLatestStatus(
                orderNo,
                userId
            );
        }

        AlipayTradeQueryRequest request =
            new AlipayTradeQueryRequest();

        AlipayTradeQueryModel model =
            new AlipayTradeQueryModel();

        model.setOutTradeNo(
            order.getOrderNo()
        );

        request.setBizModel(model);

        try {
            AlipayTradeQueryResponse response =
                alipayClient.execute(request);

            if (!response.isSuccess()) {
                /*
                 * 支付页面还未被提交时，
                 * 支付宝可能还没有创建对应交易。
                 *
                 * 这种情况继续保持 pending。
                 */
                if (ALIPAY_TRADE_NOT_EXIST.equals(
                    response.getSubCode()
                )) {
                    return buildStatusVo(
                        order,
                        payment
                    );
                }

                String errorMessage =
                    StrUtil.blankToDefault(
                        response.getSubMsg(),
                        response.getMsg()
                    );

                throw new ServiceException(
                    "支付宝订单查询失败："
                        + errorMessage
                );
            }

            /*
             * 将支付宝响应转换为统一支付结果。
             */
            MallPaymentResult paymentResult =
                MallPaymentResult.builder()
                    .orderNo(
                        order.getOrderNo()
                    )
                    .alipayTradeNo(
                        response.getTradeNo()
                    )
                    .tradeStatus(
                        response.getTradeStatus()
                    )
                    .totalAmount(
                        parseNullableAmount(
                            response.getTotalAmount()
                        )
                    )
                    .receiptAmount(
                        parseNullableAmount(
                            response.getReceiptAmount()
                        )
                    )
                    .buyerId(
                        response.getBuyerUserId()
                    )
                    .build();

            /*
             * 统一处理：
             *
             * mall_payment
             * → mall_order paid
             * → mall_delivery
             * → mall_order delivered
             */
            paymentResultService.processResult(
                paymentResult
            );

            return queryLatestStatus(
                orderNo,
                userId
            );
        } catch (AlipayApiException exception) {
            throw new ServiceException(
                "调用支付宝查询接口失败："
                    + exception.getMessage()
            );
        }
    }

    /**
     * 校验订单并创建或者复用支付流水。
     */
    private PaymentContext preparePayment(
        String orderNo,
        Long userId
    ) {
        MallOrder order = selectUserOrder(
            orderNo,
            userId
        );

        if (MallOrderStatus.PAID.equals(
            order.getOrderStatus()
        ) || MallOrderStatus.DELIVERED.equals(
            order.getOrderStatus()
        )) {
            throw new ServiceException(
                "订单已经支付"
            );
        }

        if (!MallOrderStatus.PENDING.equals(
            order.getOrderStatus()
        )) {
            throw new ServiceException(
                "当前订单状态不允许支付"
            );
        }

        LocalDateTime now =
            LocalDateTime.now();

        LocalDateTime expireTime =
            order.getExpireTime();

        if (expireTime == null
            || !expireTime.isAfter(now)) {

            /*
             * 不能更新后立即抛异常，
             * 否则事务会回滚。
             *
             * 返回 expired=true，
             * 让事务提交后再抛出异常。
             */
            closeExpiredOrder(
                order,
                now
            );

            return PaymentContext.expired(
                order
            );
        }

        BigDecimal payableAmount =
            order.getPayableAmount();

        if (payableAmount == null
            || payableAmount.compareTo(
            BigDecimal.ZERO
        ) <= 0) {
            throw new ServiceException(
                "订单支付金额不正确"
            );
        }

        MallPayment payment =
            paymentMapper.selectOne(
                Wrappers.<MallPayment>lambdaQuery()
                    .eq(
                        MallPayment::getOrderId,
                        order.getId()
                    )
                    .eq(
                        MallPayment::getChannel,
                        CHANNEL_ALIPAY
                    )
                    .last("limit 1")
            );

        /*
         * 重复点击支付时复用已有流水。
         */
        if (payment != null) {
            if (MallPaymentStatus.SUCCESS.equals(
                payment.getPaymentStatus()
            )) {
                throw new ServiceException(
                    "订单已经支付"
                );
            }

            if (MallPaymentStatus.CLOSED.equals(
                payment.getPaymentStatus()
            )) {
                throw new ServiceException(
                    "支付流水已经关闭"
                );
            }

            return PaymentContext.normal(
                order,
                payment
            );
        }

        payment = new MallPayment();

        payment.setPaymentNo(
            paymentNoGenerator.nextPaymentNo()
        );
        payment.setOrderId(
            order.getId()
        );
        payment.setOrderNo(
            order.getOrderNo()
        );
        payment.setUserId(userId);
        payment.setChannel(
            CHANNEL_ALIPAY
        );

        /*
         * 只能使用订单中保存的金额快照。
         */
        payment.setAmount(
            payableAmount
        );
        payment.setPaymentStatus(
            MallPaymentStatus.PENDING
        );
        payment.setVersion(0L);

        int rows = paymentMapper.insert(
            payment
        );

        if (rows != 1) {
            throw new ServiceException(
                "创建支付流水失败"
            );
        }

        return PaymentContext.normal(
            order,
            payment
        );
    }

    /**
     * 查询当前用户的订单。
     */
    private MallOrder selectUserOrder(
        String orderNo,
        Long userId
    ) {
        if (StrUtil.isBlank(orderNo)) {
            throw new ServiceException(
                "订单号不能为空"
            );
        }

        MallOrder order =
            orderMapper.selectOne(
                Wrappers.<MallOrder>lambdaQuery()
                    .eq(
                        MallOrder::getOrderNo,
                        orderNo.trim()
                    )
                    .eq(
                        MallOrder::getUserId,
                        userId
                    )
                    .last("limit 1")
            );

        if (order == null) {
            throw new ServiceException(
                "订单不存在"
            );
        }

        return order;
    }

    /**
     * 查询订单对应的支付宝支付流水。
     */
    private MallPayment selectPayment(
        Long orderId
    ) {
        MallPayment payment =
            paymentMapper.selectOne(
                Wrappers.<MallPayment>lambdaQuery()
                    .eq(
                        MallPayment::getOrderId,
                        orderId
                    )
                    .eq(
                        MallPayment::getChannel,
                        CHANNEL_ALIPAY
                    )
                    .last("limit 1")
            );

        if (payment == null) {
            throw new ServiceException(
                "支付流水不存在，请先发起支付"
            );
        }

        return payment;
    }

    /**
     * 重新查询并返回最新订单、支付和交付状态。
     */
    private MallPaymentStatusVo queryLatestStatus(
        String orderNo,
        Long userId
    ) {
        MallOrder latestOrder =
            selectUserOrder(
                orderNo,
                userId
            );

        MallPayment latestPayment =
            selectPayment(
                latestOrder.getId()
            );

        return buildStatusVo(
            latestOrder,
            latestPayment
        );
    }

    /**
     * 关闭超过支付期限的订单。
     */
    private void closeExpiredOrder(
        MallOrder order,
        LocalDateTime closedTime
    ) {
        MallOrder update =
            new MallOrder();

        update.setId(order.getId());
        update.setOrderStatus(
            MallOrderStatus.CLOSED
        );
        update.setClosedTime(closedTime);
        update.setVersion(
            order.getVersion()
        );

        int rows =
            orderMapper.updateById(update);

        if (rows != 1) {
            throw new ServiceException(
                "关闭过期订单失败，请重新提交"
            );
        }
    }

    /**
     * 转换支付宝返回的可空金额。
     */
    private BigDecimal parseNullableAmount(
        String amount
    ) {
        if (StrUtil.isBlank(amount)) {
            return null;
        }

        try {
            return new BigDecimal(amount);
        } catch (NumberFormatException exception) {
            throw new ServiceException(
                "支付宝金额格式不正确"
            );
        }
    }

    /**
     * 根据订单剩余时间生成支付宝超时参数。
     */
    private String buildTimeoutExpress(
        LocalDateTime expireTime
    ) {
        if (expireTime == null) {
            throw new ServiceException(
                "订单过期时间不存在"
            );
        }

        long seconds =
            Duration.between(
                LocalDateTime.now(),
                expireTime
            ).getSeconds();

        if (seconds <= 0) {
            throw new ServiceException(
                "订单已超过支付时间"
            );
        }

        long minutes = Math.max(
            1,
            (seconds + 59) / 60
        );

        return minutes + "m";
    }

    /**
     * 构造前端支付状态轮询结果。
     */
    private MallPaymentStatusVo buildStatusVo(
        MallOrder order,
        MallPayment payment
    ) {
        MallPaymentStatusVo result =
            new MallPaymentStatusVo();

        result.setOrderNo(
            order.getOrderNo()
        );
        result.setPaymentNo(
            payment.getPaymentNo()
        );
        result.setChannel(
            payment.getChannel()
        );
        result.setAmount(
            payment.getAmount()
        );
        result.setReceiptAmount(
            payment.getReceiptAmount()
        );
        result.setPaymentStatus(
            payment.getPaymentStatus()
        );
        result.setOrderStatus(
            order.getOrderStatus()
        );
        result.setTradeStatus(
            payment.getTradeStatus()
        );
        result.setAlipayTradeNo(
            payment.getAlipayTradeNo()
        );
        result.setPaidTime(
            payment.getPaidTime()
        );

        return result;
    }

    /**
     * 检查支付宝功能是否启用。
     */
    private void checkAlipayEnabled() {
        if (!alipayProperties.isEnabled()) {
            throw new ServiceException(
                "支付宝支付未启用"
            );
        }
    }

    /**
     * 支付准备结果。
     */
    private record PaymentContext(
        MallOrder order,
        MallPayment payment,
        boolean expired
    ) {

        private static PaymentContext normal(
            MallOrder order,
            MallPayment payment
        ) {
            return new PaymentContext(
                order,
                payment,
                false
            );
        }

        private static PaymentContext expired(
            MallOrder order
        ) {
            return new PaymentContext(
                order,
                null,
                true
            );
        }
    }
}
