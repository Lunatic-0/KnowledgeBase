package org.dromara.mall.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.mall.constant.MallOrderStatus;
import org.dromara.mall.constant.MallPaymentStatus;
import org.dromara.mall.domain.MallOrder;
import org.dromara.mall.domain.MallPayment;
import org.dromara.mall.domain.dto.MallPaymentResult;
import org.dromara.mall.mapper.MallOrderMapper;
import org.dromara.mall.mapper.MallPaymentMapper;
import org.dromara.mall.service.IMallDeliveryService;
import org.dromara.mall.service.IMallPaymentResultService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付查询结果统一处理服务实现。
 */
@Service
@RequiredArgsConstructor
public class MallPaymentResultServiceImpl
    implements IMallPaymentResultService {

    private static final String CHANNEL_ALIPAY =
        "alipay";

    private static final String WAIT_BUYER_PAY =
        "WAIT_BUYER_PAY";

    private static final String TRADE_SUCCESS =
        "TRADE_SUCCESS";

    private static final String TRADE_FINISHED =
        "TRADE_FINISHED";

    private static final String TRADE_CLOSED =
        "TRADE_CLOSED";

    private final MallOrderMapper orderMapper;

    private final MallPaymentMapper paymentMapper;

    private final IMallDeliveryService deliveryService;

    /**
     * 所有本地状态修改都在一个事务中完成。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processResult(
        MallPaymentResult result
    ) {
        validateResult(result);

        MallOrder order = selectOrder(
            result.getOrderNo()
        );

        MallPayment payment = selectPayment(
            order.getId()
        );

        String tradeStatus =
            result.getTradeStatus();

        if (TRADE_SUCCESS.equals(tradeStatus)
            || TRADE_FINISHED.equals(tradeStatus)) {

            processSuccess(
                order,
                payment,
                result
            );

            return;
        }

        if (TRADE_CLOSED.equals(tradeStatus)) {
            processClosed(
                order,
                payment,
                tradeStatus
            );

            return;
        }

        if (WAIT_BUYER_PAY.equals(tradeStatus)) {
            processWaiting(
                payment,
                tradeStatus
            );

            return;
        }

        throw new ServiceException(
            "未知的支付宝交易状态："
                + tradeStatus
        );
    }

    /**
     * 支付成功并自动交付。
     */
    private void processSuccess(
        MallOrder order,
        MallPayment payment,
        MallPaymentResult result
    ) {
        checkAmount(
            order.getPayableAmount(),
            result.getTotalAmount()
        );

        BigDecimal receiptAmount =
            result.getReceiptAmount() != null
                ? result.getReceiptAmount()
                : result.getTotalAmount();

        /*
         * 已经交付时直接返回。
         * 重复轮询不会重复创建交付记录。
         */
        if (MallOrderStatus.DELIVERED.equals(
            order.getOrderStatus()
        )) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        /*
         * 第一步：更新支付流水。
         */
        if (!MallPaymentStatus.SUCCESS.equals(
            payment.getPaymentStatus()
        )) {
            MallPayment paymentUpdate =
                new MallPayment();

            paymentUpdate.setId(payment.getId());
            paymentUpdate.setPaymentStatus(
                MallPaymentStatus.SUCCESS
            );
            paymentUpdate.setTradeStatus(
                result.getTradeStatus()
            );
            paymentUpdate.setAlipayTradeNo(
                result.getAlipayTradeNo()
            );
            paymentUpdate.setBuyerId(
                result.getBuyerId()
            );
            paymentUpdate.setReceiptAmount(
                receiptAmount
            );
            paymentUpdate.setPaidTime(now);
            paymentUpdate.setVersion(
                payment.getVersion()
            );

            int paymentRows =
                paymentMapper.updateById(
                    paymentUpdate
                );

            if (paymentRows != 1) {
                throw new ServiceException(
                    "支付流水状态更新失败"
                );
            }
        }

        /*
         * 第二步：将订单更新为已支付。
         */
        if (!MallOrderStatus.PAID.equals(
            order.getOrderStatus()
        )) {
            MallOrder paidUpdate =
                new MallOrder();

            paidUpdate.setId(order.getId());
            paidUpdate.setOrderStatus(
                MallOrderStatus.PAID
            );
            paidUpdate.setPaidAmount(
                receiptAmount
            );
            paidUpdate.setPaidTime(now);
            paidUpdate.setVersion(
                order.getVersion()
            );

            int paidRows =
                orderMapper.updateById(
                    paidUpdate
                );

            if (paidRows != 1) {
                throw new ServiceException(
                    "订单支付状态更新失败"
                );
            }
        }

        /*
         * 乐观锁版本已经变化，必须重新查询订单。
         */
        MallOrder paidOrder =
            orderMapper.selectById(
                order.getId()
            );

        if (paidOrder == null) {
            throw new ServiceException(
                "支付后重新读取订单失败"
            );
        }

        /*
         * 第三步：幂等创建资料交付记录。
         */
        deliveryService.deliverPaidOrder(
            paidOrder
        );

        /*
         * 第四步：将订单标记为已交付。
         */
        if (!MallOrderStatus.DELIVERED.equals(
            paidOrder.getOrderStatus()
        )) {
            MallOrder deliveredUpdate =
                new MallOrder();

            deliveredUpdate.setId(
                paidOrder.getId()
            );
            deliveredUpdate.setOrderStatus(
                MallOrderStatus.DELIVERED
            );
            deliveredUpdate.setDeliveredTime(
                LocalDateTime.now()
            );
            deliveredUpdate.setVersion(
                paidOrder.getVersion()
            );

            int deliveredRows =
                orderMapper.updateById(
                    deliveredUpdate
                );

            if (deliveredRows != 1) {
                throw new ServiceException(
                    "订单交付状态更新失败"
                );
            }
        }
    }

    /**
     * 支付宝交易关闭。
     */
    private void processClosed(
        MallOrder order,
        MallPayment payment,
        String tradeStatus
    ) {
        /*
         * 已支付或已交付的订单不能被覆盖为关闭。
         */
        if (MallPaymentStatus.SUCCESS.equals(
            payment.getPaymentStatus()
        ) || MallOrderStatus.PAID.equals(
            order.getOrderStatus()
        ) || MallOrderStatus.DELIVERED.equals(
            order.getOrderStatus()
        )) {
            return;
        }

        if (!MallPaymentStatus.CLOSED.equals(
            payment.getPaymentStatus()
        )) {
            MallPayment paymentUpdate =
                new MallPayment();

            paymentUpdate.setId(payment.getId());
            paymentUpdate.setPaymentStatus(
                MallPaymentStatus.CLOSED
            );
            paymentUpdate.setTradeStatus(
                tradeStatus
            );
            paymentUpdate.setVersion(
                payment.getVersion()
            );

            int paymentRows =
                paymentMapper.updateById(
                    paymentUpdate
                );

            if (paymentRows != 1) {
                throw new ServiceException(
                    "支付流水关闭失败"
                );
            }
        }

        if (!MallOrderStatus.CLOSED.equals(
            order.getOrderStatus()
        )) {
            MallOrder orderUpdate =
                new MallOrder();

            orderUpdate.setId(order.getId());
            orderUpdate.setOrderStatus(
                MallOrderStatus.CLOSED
            );
            orderUpdate.setClosedTime(
                LocalDateTime.now()
            );
            orderUpdate.setVersion(
                order.getVersion()
            );

            int orderRows =
                orderMapper.updateById(
                    orderUpdate
                );

            if (orderRows != 1) {
                throw new ServiceException(
                    "订单关闭失败"
                );
            }
        }
    }

    /**
     * 等待用户支付。
     */
    private void processWaiting(
        MallPayment payment,
        String tradeStatus
    ) {
        if (tradeStatus.equals(
            payment.getTradeStatus()
        )) {
            return;
        }

        MallPayment update =
            new MallPayment();

        update.setId(payment.getId());
        update.setTradeStatus(tradeStatus);
        update.setVersion(
            payment.getVersion()
        );

        int rows = paymentMapper.updateById(
            update
        );

        if (rows != 1) {
            throw new ServiceException(
                "支付等待状态更新失败"
            );
        }
    }

    /**
     * 根据订单号查询订单。
     */
    private MallOrder selectOrder(
        String orderNo
    ) {
        MallOrder order =
            orderMapper.selectOne(
                Wrappers.<MallOrder>lambdaQuery()
                    .eq(
                        MallOrder::getOrderNo,
                        orderNo
                    )
                    .last("limit 1")
            );

        if (order == null) {
            throw new ServiceException(
                "本地订单不存在"
            );
        }

        return order;
    }

    /**
     * 查询支付宝支付流水。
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
                "本地支付流水不存在"
            );
        }

        return payment;
    }

    /**
     * 校验支付金额。
     */
    private void checkAmount(
        BigDecimal expectedAmount,
        BigDecimal actualAmount
    ) {
        if (expectedAmount == null
            || actualAmount == null) {
            throw new ServiceException(
                "支付金额不能为空"
            );
        }

        if (expectedAmount.compareTo(
            actualAmount
        ) != 0) {
            throw new ServiceException(
                "支付宝金额与订单金额不一致"
            );
        }
    }

    /**
     * 校验支付结果。
     */
    private void validateResult(
        MallPaymentResult result
    ) {
        if (result == null) {
            throw new ServiceException(
                "支付结果不能为空"
            );
        }

        if (result.getOrderNo() == null
            || result.getOrderNo().isBlank()) {
            throw new ServiceException(
                "商户订单号不能为空"
            );
        }

        if (result.getTradeStatus() == null
            || result.getTradeStatus().isBlank()) {
            throw new ServiceException(
                "支付宝交易状态不能为空"
            );
        }
    }
}
