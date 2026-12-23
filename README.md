# KnowledgeBase

考研知识库校企实训团队项目，个人负责商城后端和联调。保留前后端原框架说明和许可证。

1. 使用 create_db.sql 创建 MySQL 数据库，查看 RuoYi-Vue-Plus-5.X/script/sql 下的初始化脚本（含 mall.sql），按启用模块导入。初始化密码哈希已禁用，需设置本地管理员密码。
2. 启动 Redis，配置 ruoyi-admin/src/main/resources 中的数据库、Redis、接口加密密钥及支付宝沙箱配置。私钥文件由本机提供。使用 Maven 导入后端父工程并运行 ruoyi-admin。
3. 在 plus-ui-5.X 中配置 .env.development 的接口地址和匹配的密钥，执行 npm ci 和 npm run dev。
