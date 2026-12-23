package com.ruoyi.material.common;

/**
 * 常量定义
 */
public class Constants {
    public static final int DEL_FLAG_EXIST = 0;
    public static final int DEL_FLAG_DELETED = 2;
    public static final String FILE_BASE_DIR = "./database";
    // user_id 可用字符: A-Z a-z @ . & # $ % 数字
    public static final String USER_ID_PATTERN = "^[A-Za-z0-9@.&#$%]+$";
    // tag_type 支持中英文，不允许空格
    public static final String TAG_TYPE_PATTERN = "^[\\u4e00-\\u9fa5A-Za-z]+$";
}
