package com.mall.common;

public class ResultCode {

    public static final int SUCCESS = 200;
    public static final int ERROR = 500;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int PARAM_ERROR = 400;

    // 用户相关
    public static final int USER_NOT_EXIST = 1001;
    public static final int USER_PASSWORD_ERROR = 1002;
    public static final int USER_DISABLED = 1003;
    public static final int USER_ALREADY_EXIST = 1004;

    // 商品相关
    public static final int PRODUCT_NOT_EXIST = 2001;
    public static final int PRODUCT_OFF_SHELF = 2002;
    public static final int PRODUCT_STOCK_NOT_ENOUGH = 2003;

    // 订单相关
    public static final int ORDER_NOT_EXIST = 3001;
    public static final int ORDER_STATUS_ERROR = 3002;
    public static final int ORDER_CART_EMPTY = 3003;

    // 评价相关
    public static final int REVIEW_ALREADY_EXIST = 4001;
    public static final int REVIEW_NOT_EXIST = 4002;
    public static final int ORDER_NOT_COMPLETED = 4003;
}
