-- 1.选择数据库
USE `ry-vue`;

-- 2. 创建文件记录表（新增 is_liked, summary, link 列）
CREATE TABLE IF NOT EXISTS material_data (
    -- 基础信息
    file_id       INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '文件记录唯一标识，主键，自增',
    user_id       VARCHAR(100) NOT NULL COMMENT '邮箱/手机号，仅支持英文字符（A-Z，a-z,@,.,&,#,$,%）和数字',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名（用户上传时的完整名称）',
    storage_name  VARCHAR(255) NOT NULL COMMENT '存储文件名（业务规则：通常同原始名，重名时追加_2、_3...）',
    file_path     VARCHAR(500) NOT NULL COMMENT '相对存储路径（如 /upload/2024/01/01/uuid.pdf）',
    file_size     DOUBLE NOT NULL COMMENT '文件大小（字节），浮点数存储',
    file_ext      VARCHAR(20) NOT NULL COMMENT '文件扩展名（如 pdf、jpg、txt）',
    tag_type      VARCHAR(50) NOT NULL DEFAULT '全部' COMMENT '资料类型，默认"全部"，仅支持中英文字符，无空格',

    -- 审计与用户信息
    create_by     VARCHAR(100) NOT NULL COMMENT '上传者用户名（user_id）',
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间，默认当前时间',
    update_by     VARCHAR(100) DEFAULT NULL COMMENT '最后更新者用户名',
    update_time   DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间，记录更新时自动刷新',

    -- 逻辑删除 & 点赞标记
    del_flag      TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记（0-存在，2-已删除）',
    del_time      DATETIME DEFAULT NULL COMMENT '逻辑删除时间（回收站用）',
    is_liked      TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否被点赞（0-否，1-是）',

    -- 扩展长文本字段
    summary       TEXT DEFAULT NULL COMMENT '资料摘要（长文本，可空）',
    link          TEXT DEFAULT NULL COMMENT '资料链接（如外部URL或引用地址，可空）',

    -- 主键与约束
    PRIMARY KEY (file_id),

    -- 常用查询索引
    KEY idx_user_id (user_id),
    KEY idx_create_by (create_by),
    KEY idx_del_flag_create_time (del_flag, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件上传记录表';

-- 3. 插入测试数据（部分记录带有 summary 和 link）
INSERT INTO material_data (
    user_id, original_name, storage_name, file_path, file_size, file_ext,
    tag_type, create_by, create_time, update_by, update_time,
    del_flag, del_time,
    summary, link
) VALUES
-- 1. 用户 A 上传的一份 PDF 报告（首次上传，无重名），带摘要和链接
(
    'user_a@example.com',
    '2024年度财务报告.pdf',
    '2024年度财务报告.pdf',
    '/upload/2024/06/01/a1b2c3d4e5f6.pdf',
    2048576.0,
    'pdf',
    '财务资料',
    'user_a@example.com',
    '2024-06-01 09:30:00',
    'user_a@example.com',
    '2024-06-01 09:30:00',
    0,
    NULL,
    '2024年度公司财务报告，包含利润表、资产负债表及现金流量表，数据截至2024年5月。',
    'https://example.com/report/2024'
),

-- 2. 同一用户 A 再次上传同名 PDF（触发重名规则，追加 _2），无摘要和链接
(
    'user_a@example.com',
    '2024年度财务报告.pdf',
    '2024年度财务报告_2.pdf',
    '/upload/2024/06/01/b2c3d4e5f6g7.pdf',
    2105344.0,
    'pdf',
    '财务资料',
    'user_a@example.com',
    '2024-06-02 14:20:00',
    'user_a@example.com',
    '2024-06-02 14:20:00',
    0,
    NULL,
    NULL,
    NULL
),

-- 3. 用户 B 上传一张产品图片（jpg），无摘要和链接
(
    'user_b@163.com',
    '产品主图.jpg',
    '产品主图.jpg',
    '/upload/2024/06/03/c3d4e5f6g7h8.jpg',
    563200.0,
    'jpg',
    '图片素材',
    'user_b@163.com',
    '2024-06-03 11:10:00',
    'user_b@163.com',
    '2024-06-03 11:10:00',
    0,
    NULL,
    NULL,
    NULL
),

-- 4. 用户 C 上传一份技术文档（txt），标签为“技术文档”，无摘要和链接
(
    'user_c#2024',
    '接口说明文档.txt',
    '接口说明文档.txt',
    '/upload/2024/06/04/d4e5f6g7h8i9.txt',
    15360.0,
    'txt',
    '技术文档',
    'user_c#2024',
    '2024-06-04 16:45:00',
    'user_c#2024',
    '2024-06-04 16:45:00',
    0,
    NULL,
    NULL,
    NULL
),

-- 5. 用户 D 上传一份 Excel 表格，文件名含特殊字符，带摘要和链接
(
    'user_d@data.org',
    '销售数据-2024Q2.xlsx',
    '销售数据-2024Q2.xlsx',
    '/upload/2024/06/05/e5f6g7h8i9j0.xlsx',
    98304.0,
    'xlsx',
    '业务数据',
    'user_d@data.org',
    '2024-06-05 08:00:00',
    'user_d@data.org',
    '2024-06-05 08:00:00',
    0,
    NULL,
    '2024年第二季度销售数据汇总，按区域和产品分类，包含月度趋势分析。',
    'https://example.com/sales/Q2-2024'
),

-- 6. 用户 A 第三次上传同名 PDF（追加 _3），展示多次重名处理，无摘要和链接
(
    'user_a@example.com',
    '2024年度财务报告.pdf',
    '2024年度财务报告_3.pdf',
    '/upload/2024/06/06/f6g7h8i9j0k1.pdf',
    2187264.0,
    'pdf',
    '财务资料',
    'user_a@example.com',
    '2024-06-06 10:30:00',
    'user_a@example.com',
    '2024-06-06 10:30:00',
    0,
    NULL,
    NULL,
    NULL
);