-- =========================================================
-- 商城、订单、支付模块
-- MySQL 8.x
-- 在当前 RuoYi 业务数据库中执行，不创建新数据库
-- =========================================================

-- ----------------------------
-- 1. 商城商品
-- ----------------------------
CREATE TABLE IF NOT EXISTS mall_product
(
    id              BIGINT         NOT NULL COMMENT '商品ID',
    tenant_id       VARCHAR(20)    NOT NULL DEFAULT '000000' COMMENT '租户编号',

    title           VARCHAR(200)   NOT NULL COMMENT '商品标题',
    product_type    VARCHAR(30)    NOT NULL COMMENT '商品类型：PDF/VIDEO/NOTE',
    subject         VARCHAR(50)    NOT NULL COMMENT '所属科目',
    price           DECIMAL(10, 2) NOT NULL COMMENT '销售价格',

    description     TEXT                    COMMENT '商品介绍',
    cover_url       VARCHAR(500)            COMMENT '封面地址',
    trial_url       VARCHAR(500)            COMMENT '试读地址',
    material_id     BIGINT                  COMMENT '关联资料ID',

    sales_count     BIGINT         NOT NULL DEFAULT 0 COMMENT '销量',
    product_status  VARCHAR(20)    NOT NULL DEFAULT 'offline'
    COMMENT '商品状态：online/offline',

    is_hot          TINYINT(1)     NOT NULL DEFAULT 0 COMMENT '是否热门',
    is_new          TINYINT(1)     NOT NULL DEFAULT 0 COMMENT '是否新品',
    sort            INT            NOT NULL DEFAULT 0 COMMENT '显示顺序',

    create_dept     BIGINT                  COMMENT '创建部门',
    create_by       BIGINT                  COMMENT '创建者',
    create_time     DATETIME                COMMENT '创建时间',
    update_by       BIGINT                  COMMENT '更新者',
    update_time     DATETIME                COMMENT '更新时间',
    del_flag        BIGINT         NOT NULL DEFAULT 0 COMMENT '删除标志',

    PRIMARY KEY (id),
    KEY idx_mall_product_list
(tenant_id, product_status, sort, create_time),
    UNIQUE KEY uk_mall_order_request
(tenant_id, user_id, request_id),
    KEY idx_mall_product_subject
(tenant_id, subject, product_type)
    ) ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_unicode_ci
    COMMENT = '商城商品表';


-- ----------------------------
-- 2. 商城订单
-- ----------------------------
CREATE TABLE IF NOT EXISTS mall_order
(
    id                  BIGINT         NOT NULL COMMENT '订单ID',
    tenant_id           VARCHAR(20)    NOT NULL DEFAULT '000000' COMMENT '租户编号',

    order_no            VARCHAR(40)    NOT NULL COMMENT '商户订单号',
    request_id          varchar(64)    NOT NULL COMMENT '客户端请求唯一标识',
    user_id             BIGINT         NOT NULL COMMENT '购买用户ID',
    username            VARCHAR(100)            COMMENT '购买用户名',

    product_id          BIGINT         NOT NULL COMMENT '商品ID',
    material_id         BIGINT                  COMMENT '关联资料ID',

    -- 商品快照：商品修改后不影响历史订单
    product_title       VARCHAR(200)   NOT NULL COMMENT '商品标题快照',
    product_type        VARCHAR(30)    NOT NULL COMMENT '商品类型快照',
    product_subject     VARCHAR(50)    NOT NULL COMMENT '科目快照',
    product_price       DECIMAL(10, 2) NOT NULL COMMENT '商品价格快照',

    payable_amount      DECIMAL(10, 2) NOT NULL COMMENT '应付金额',
    paid_amount         DECIMAL(10, 2)          COMMENT '实付金额',

    payment_channel     VARCHAR(30)    NOT NULL DEFAULT 'alipay'

    COMMENT '支付渠道：alipay',

    order_status        VARCHAR(20)    NOT NULL DEFAULT 'pending'
    COMMENT '订单状态：pending/paid/delivered/closed/refunded',

    expire_time         DATETIME       NOT NULL COMMENT '订单过期时间',
    paid_time           DATETIME                COMMENT '支付时间',
    delivered_time      DATETIME                COMMENT '资料交付时间',
    closed_time         DATETIME                COMMENT '订单关闭时间',

    version             BIGINT         NOT NULL DEFAULT 0 COMMENT '乐观锁版本',

    create_dept         BIGINT                  COMMENT '创建部门',
    create_by           BIGINT                  COMMENT '创建者',
    create_time         DATETIME                COMMENT '创建时间',
    update_by           BIGINT                  COMMENT '更新者',
    update_time         DATETIME                COMMENT '更新时间',
    del_flag            BIGINT         NOT NULL DEFAULT 0 COMMENT '删除标志',



    PRIMARY KEY (id),
    UNIQUE KEY uk_mall_order_no (order_no),
    KEY idx_mall_order_user
(tenant_id, user_id, create_time),
    KEY idx_mall_order_status
(tenant_id, order_status, create_time),
    KEY idx_mall_order_expire
(order_status, expire_time)
    ) ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_unicode_ci
    COMMENT = '商城订单表';


-- ----------------------------
-- 3. 支付流水
-- ----------------------------
CREATE TABLE IF NOT EXISTS mall_payment
(
    id                      BIGINT         NOT NULL COMMENT '支付流水ID',
    tenant_id               VARCHAR(20)    NOT NULL DEFAULT '000000' COMMENT '租户编号',

    payment_no              VARCHAR(40)    NOT NULL COMMENT '内部支付流水号',
    order_id                BIGINT         NOT NULL COMMENT '订单ID',
    order_no                VARCHAR(40)    NOT NULL COMMENT '商户订单号',
    user_id                 BIGINT         NOT NULL COMMENT '支付用户ID',

    channel                 VARCHAR(30)    NOT NULL DEFAULT 'alipay'
    COMMENT '支付渠道',
    payment_status          VARCHAR(20)    NOT NULL DEFAULT 'pending'
    COMMENT '支付状态：pending/success/closed/refunded',

    amount                  DECIMAL(10, 2) NOT NULL COMMENT '请求支付金额',
    receipt_amount          DECIMAL(10, 2)          COMMENT '支付宝实收金额',

    alipay_trade_no         VARCHAR(64)             COMMENT '支付宝交易号',
    buyer_id                VARCHAR(64)             COMMENT '支付宝买家ID',
    seller_id               VARCHAR(64)             COMMENT '支付宝卖家ID',
    notify_id               VARCHAR(128)            COMMENT '支付宝通知ID',
    trade_status            VARCHAR(40)             COMMENT '支付宝交易状态',

    paid_time               DATETIME                COMMENT '支付成功时间',
    notify_time             DATETIME                COMMENT '最后通知处理时间',

    version                 BIGINT         NOT NULL DEFAULT 0 COMMENT '乐观锁版本',

    create_dept             BIGINT                  COMMENT '创建部门',
    create_by               BIGINT                  COMMENT '创建者',
    create_time             DATETIME                COMMENT '创建时间',
    update_by               BIGINT                  COMMENT '更新者',
    update_time             DATETIME                COMMENT '更新时间',

    PRIMARY KEY (id),
    UNIQUE KEY uk_mall_payment_no (payment_no),
    UNIQUE KEY uk_mall_payment_order (order_no),
    UNIQUE KEY uk_mall_payment_trade_no (alipay_trade_no),
    KEY idx_mall_payment_user
(tenant_id, user_id, create_time),
    KEY idx_mall_payment_status
(tenant_id, payment_status, create_time)
    ) ENGINE = InnoDB
    DEFAULT CHARSET = utf8mb4
    COLLATE = utf8mb4_unicode_ci
    COMMENT = '商城支付流水表';

---4。 交付详情


CREATE TABLE mall_delivery
(
                               id bigint NOT NULL COMMENT '主键',

                               tenant_id varchar(20) NOT NULL DEFAULT '000000'
                                   COMMENT '租户编号',

                               delivery_no varchar(40) NOT NULL
                                   COMMENT '交付流水号',

                               order_id bigint NOT NULL
                                   COMMENT '订单ID',

                               order_no varchar(40) NOT NULL
                                   COMMENT '商户订单号',

                               user_id bigint NOT NULL
                                   COMMENT '购买用户ID',

                               material_id bigint NOT NULL
                                   COMMENT '交付资料ID',

                               product_title varchar(200) NOT NULL
                                   COMMENT '商品标题快照',

                               delivery_status varchar(20) NOT NULL DEFAULT 'delivered'
                                   COMMENT '交付状态：delivered/failed',

                               delivered_time datetime NOT NULL
                                   COMMENT '交付时间',

                               failure_reason varchar(500) DEFAULT NULL
                                   COMMENT '交付失败原因',

                               version bigint NOT NULL DEFAULT 0
                                   COMMENT '乐观锁版本',

                               create_dept bigint DEFAULT NULL
                                   COMMENT '创建部门',

                               create_by bigint DEFAULT NULL
                                   COMMENT '创建者',

                               create_time datetime DEFAULT NULL
                                   COMMENT '创建时间',

                               update_by bigint DEFAULT NULL
                                   COMMENT '更新者',

                               update_time datetime DEFAULT NULL
                                   COMMENT '更新时间',

                               del_flag bigint NOT NULL DEFAULT 0
                                   COMMENT '删除标志',

                               PRIMARY KEY (id),

                               UNIQUE KEY uk_mall_delivery_no (
                                   delivery_no
                                   ),

                               UNIQUE KEY uk_mall_delivery_order (
                                   tenant_id,
                                   order_id
                                   ),

                               UNIQUE KEY uk_mall_delivery_order_no (
                                   tenant_id,
                                   order_no
                                   ),

                               KEY idx_mall_delivery_user (
        tenant_id,
        user_id,
        delivered_time
    ),

                               KEY idx_mall_delivery_material (
        tenant_id,
        user_id,
        material_id
    )
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='商城数字资料交付记录';
