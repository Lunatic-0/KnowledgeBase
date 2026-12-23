# material_administration 模块说明

`material_administration` 是一个面向资料/文件管理的后端模块，负责资料上传、元数据入库、分页查询、详情查看、编辑、软删除等能力。模块采用 Controller-Service-Mapper 三层结构，基于 Spring Boot + MyBatis-Plus 实现，可独立运行，也可作为 RuoYi-Vue-Plus 的子模块使用。

---

## 1. 模块定位

该模块主要用于管理用户上传的文件及其辅助信息，核心目标包括：

- 上传文件后自动生成记录
- 保存文件的原始名称、存储名称、路径、大小、扩展名、标签等信息
- 支持按用户、收藏状态、分类标签进行查询
- 支持局部编辑资料信息
- 支持逻辑删除，避免误删造成的数据丢失

---

## 2. 主要功能

### 2.1 文件上传

- 接口：POST /materials/upload
- 采用 multipart/form-data 上传
- 文件会被保存到本地目录 `./database/{userId}/`
- 若同名文件已存在，会自动重命名为 `原文件名_2`、`原文件名_3` ……
- 上传后会自动写入数据库记录，包括：
    - `file_path`
    - `file_size`
    - `file_ext`
    - `storage_name`

### 2.2 资料新增

- 接口：POST /materials
- 用于“文件已经存在，仅新增数据库记录”的场景
- 可手工录入或用于数据迁移

### 2.3 资料分页查询

- 接口：GET /materials
- 支持分页参数：`pageNum`、`pageSize`
- 支持查询条件：
    - `userId`
    - `isLiked`
    - `tagType`
- 支持你要求的组合查询：
    - `userId + isLiked`
    - `userId + isLiked + tagType`
- 默认过滤逻辑删除记录

### 2.4 资料详情

- 接口：GET /materials/{id}
- 根据主键返回单条资料信息

### 2.5 编辑资料

- 接口：PUT /materials/{id}
- 支持按需修改：
    - `userId`
    - `originalName`
    - `tagType`
    - `link`
    - `isLiked`
    - `summary`
- `updateBy` 会自动更新
- 如果修改了 `userId`，系统会同步调整本地文件目录，避免数据库路径与实际文件不一致

### 2.6 软删除

- 接口：DELETE /materials/{id}?operator=xxx
- 仅更新 `del_flag` 和 `del_time`
- 便于后续做回收站或恢复功能

---

## 3. 数据库说明

当前模块使用本地数据库 `ry-vue` 中的 `material_data` 表。

### 3.1 数据库连接配置

- 数据库名：`ry-vue`
- 用户名：`root`
- 密码：`1234`

### 3.2 字段说明

| 字段名 | 类型 | 说明 |
|---|---|---|
| file_id | int | 主键，自增，文件记录唯一标识 |
| user_id | varchar | 用户标识，邮箱/手机号 |
| original_name | varchar | 原始文件名 |
| storage_name | varchar | 存储文件名 |
| file_path | varchar | 文件相对路径 |
| file_size | double | 文件大小（字节） |
| file_ext | varchar | 文件扩展名 |
| tag_type | varchar | 资料类型 |
| create_by | varchar | 创建者 |
| create_time | datetime | 创建时间 |
| update_by | varchar | 最后更新者 |
| update_time | datetime | 最后更新时间 |
| del_flag | tinyint | 逻辑删除标记，0-存在，2-已删除 |
| del_time | datetime | 删除时间 |
| is_liked | tinyint | 收藏状态，0-不收藏，1-收藏 |
| link | text | 资料链接 |
| summary | text | 资料摘要 |

### 3.3 建表 SQL
数据库中运行脚本
material_administration\script\material_administration_database.sql

## 4. 关键代码结构

- `src/main/java/com/ruoyi/material/controller/DataInfoController.java`：接口入口
- `src/main/java/com/ruoyi/material/service/IDataInfoService.java`：业务接口
- `src/main/java/com/ruoyi/material/service/impl/DataInfoServiceImpl.java`：业务实现
- `src/main/java/com/ruoyi/material/mapper/DataInfoMapper.java`：MyBatis-Plus Mapper
- `src/main/java/com/ruoyi/material/entity/DataInfo.java`：数据库实体
- `src/main/java/com/ruoyi/material/dto/`：新增、编辑、查询 DTO
- `src/main/java/com/ruoyi/material/util/FileUtil.java`：文件保存、去重、删除、大小计算
- `src/main/java/com/ruoyi/material/common/`：返回体、分页体、常量、异常等

---

## 5. 运行环境要求

- JDK：建议 17
- Maven：3.8+
- MySQL：8.x
- 系统：Windows / Linux / macOS 均可

---

## 6. 配置说明

请在 `application.properties` 或 `application.yml` 中配置数据库连接：

```properties
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/ry-vue?useUnicode=true&characterEncoding=utf8&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=1234
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

mybatis-plus.configuration.map-underscore-to-camel-case=true
```

如果你是在 RuoYi 主工程中运行，请确保父工程已经正确引入 `material_administration` 子模块。

---

## 7. 启动方式

### 7.1 在仓库根目录启动

```bash
mvn -pl material_administration -am spring-boot:run
```

### 7.2 进入模块目录启动

```bash
cd material_administration
mvn spring-boot:run
```

### 7.3 打包后运行

```bash
mvn -pl material_administration -am clean package -DskipTests
java -jar material_administration/target/*.jar
```

> 如果 JAR 名称不同，请以 `target/` 下的实际文件名为准。

---

## 8. 接口说明与示例

### 8.1 文件上传

- 方法：POST
- 路径：`/materials/upload`
- 类型：multipart/form-data

参数：

- `userId`：必填
- `file`：必填
- `tagType`：可选，默认“全部”

示例：

```bash
curl -X POST "http://localhost:8080/materials/upload" ^
    -F "userId=user@example.com" ^
    -F "file=@./example.pdf" ^
    -F "tagType=笔记"
```

### 8.2 资料新增

- 方法：POST
- 路径：`/materials`

示例请求体：

```json
{
    "userId": "user@example.com",
    "originalName": "example.pdf",
    "storageName": "example.pdf",
    "tagType": "全部",
    "isLiked": 0,
    "link": null,
    "summary": null
}
```

### 8.3 分页查询

- 方法：GET
- 路径：`/materials`

支持参数：

- `pageNum`
- `pageSize`
- `userId`
- `isLiked`
- `tagType`

示例 1：按用户查询

```bash
curl "http://localhost:8080/materials?pageNum=1&pageSize=10&userId=user@example.com"
```

示例 2：按用户 + 收藏状态查询

```bash
curl "http://localhost:8080/materials?pageNum=1&pageSize=10&userId=user@example.com&isLiked=1"
```

示例 3：按用户 + 收藏状态 + 分类查询

```bash
curl "http://localhost:8080/materials?pageNum=1&pageSize=10&userId=user@example.com&isLiked=1&tagType=笔记"
```

### 8.4 资料详情

- 方法：GET
- 路径：`/materials/{id}`

示例：

```bash
curl "http://localhost:8080/materials/123"
```

### 8.5 编辑资料

- 方法：PUT
- 路径：`/materials/{id}`

编辑时只需传入要修改的字段，`fileId` 由路径提供，其他字段可选。

示例请求体：

```json
{
    "fileId": 123,
    "userId": "user@example.com",
    "originalName": "newname.pdf",
    "tagType": "笔记",
    "isLiked": 1,
    "link": "https://example.com/doc",
    "summary": "这是摘要"
}
```

示例：

```bash
curl -X PUT "http://localhost:8080/materials/123" ^
    -H "Content-Type: application/json" ^
    -d "{\"fileId\":123,\"userId\":\"user@example.com\",\"tagType\":\"笔记\",\"isLiked\":1}"
```

### 8.6 软删除

- 方法：DELETE
- 路径：`/materials/{id}`

示例：

```bash
curl -X DELETE "http://localhost:8080/materials/123?operator=admin"
```

---

## 9. 文件存储规则

- 上传文件统一存放在 `./database/{userId}/`
- 同名文件自动追加序号，避免覆盖
- 删除资料默认只做逻辑删除，不会立即删除磁盘文件
- 如果后续需要回收站或恢复功能，可以基于 `del_flag` 和 `del_time` 扩展

---

## 10. 测试建议

建议按下面顺序验证：

1. 配置数据库并启动 MySQL
2. 确认 `material_data` 表结构与最新字段一致
3. 启动后端服务
4. 测试文件上传
5. 测试分页查询，重点验证：
     - `userId`
     - `userId + isLiked`
     - `userId + isLiked + tagType`
6. 测试编辑接口，验证局部更新是否生效
7. 测试软删除后是否默认过滤

---

## 11. 注意事项

- `userId` 只允许英文、数字及少量符号
- `tagType` 不允许空格，建议统一使用字典值
- `isLiked` 只支持 `0` 或 `1`
- `summary` 和 `link` 允许为空
- 若修改 `userId`，本地文件路径也会随之变更

---

## 12. 可扩展方向

- 增加收藏/取消收藏接口
- 增加摘要自动生成
- 增加链接有效性校验
- 增加按时间、文件类型、关键词的复合搜索



