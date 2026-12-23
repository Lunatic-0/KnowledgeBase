package org.dromara.mall.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 商城商品状态。
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MallProductStatus {

    /**
     * 已上架。
     */
    public static final String ONLINE = "online";

    /**
     * 已下架。
     */
    public static final String OFFLINE = "offline";
}
