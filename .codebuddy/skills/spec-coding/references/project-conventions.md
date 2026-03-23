# 商城项目开发约定规范

## 技术栈
- SpringBoot 2.7.18 + MyBatisPlus 3.5.5 + MySQL 8.0
- Java 19，Maven 构建（/tmp/apache-maven-3.9.6/bin/mvn）
- JWT 认证（io.jsonwebtoken:jjwt:0.9.1）
- Swagger：springdoc-openapi-ui 1.7.0
- 服务端口：8091，context-path：/api

## 包结构
```
com.mall
├── controller/     # REST 接口层，加 @Tag/@Operation/@Parameter
├── service/        # 接口层
│   └── impl/       # 实现层
├── mapper/         # MyBatisPlus Mapper 接口
├── entity/         # 数据库实体（继承 BaseEntity）
├── dto/            # 请求参数 DTO
├── vo/             # 响应视图 VO
├── config/         # 配置类
├── common/         # Result、ResultCode 统一响应
├── exception/      # GlobalExceptionHandler、BusinessException
├── interceptor/    # AuthInterceptor（JWT 认证）
└── utils/          # JwtUtils、PasswordUtils
```

## 代码规范

### Entity
- 继承 `BaseEntity`（含 id、createTime、updateTime、deleted 逻辑删除）
- 加 `@TableName("表名")`
- 字段加 `@TableField`，忽略非DB字段用 `@TableField(exist = false)`

### 统一响应
```java
// 成功（有数据）
return Result.success(data);
// 成功（无数据）
return Result.success();
// 失败
throw new BusinessException(ResultCode.XXX, "错误信息");
```

### 认证
- 需要登录的接口：从 `AuthInterceptor.USER_ID_HOLDER.get()` 取当前用户 ID
- 不需要认证的接口：在 `WebMvcConfig.excludePathPatterns` 中添加路径
- Swagger 中需要认证的接口：在 `@Operation` 中加 `description = "需要登录 Token"`

### MyBatisPlus
- 简单查询用 Lambda：`lambdaQuery().eq(...).list()`
- 分页：注入 `Page<T>` 对象，调用 `service.page(page, wrapper)`
- 复杂 SQL：在 `resources/mapper/` 下写 XML

### 数据库
- 数据库名：`mall_db`
- 所有表必须有：`id BIGINT AUTO_INCREMENT PRIMARY KEY`、`create_time`、`update_time`、`deleted TINYINT DEFAULT 0`
- 字段命名：snake_case（自动映射到 camelCase）
- 初始化 SQL 文件：`src/main/resources/db/init.sql`（追加，不覆盖）

### Maven 依赖
- 新增依赖直接加到 `pom.xml` 的 `<dependencies>` 块
- 打包命令：`/tmp/apache-maven-3.9.6/bin/mvn clean package -DskipTests`

### 启动与验证
```bash
# 停止旧服务
pkill -f "mall-system"
# 启动
nohup java -jar target/mall-system-1.0.0.jar > /tmp/mall.log 2>&1 &
# 验证
curl -s http://localhost:8091/api/swagger-ui/index.html
```

## 已有模块（Sprint 1）
- 用户（注册/登录/信息）
- 商品分类（树形结构）
- 商品（分页/详情/管理）
- 购物车（增删改查/选中）
- 订单（创建/支付/收货/取消）
- 收货地址（增删改查/默认）
