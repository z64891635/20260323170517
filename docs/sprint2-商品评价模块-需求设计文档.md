# Sprint 2 - 商品评价模块 需求设计文档

| 属性 | 内容 |
|------|------|
| **项目** | 商城系统（mall-system） |
| **迭代** | Sprint 2 |
| **模块** | 商品评价 |
| **文档版本** | v1.0 |
| **创建日期** | 2026-03-23 |
| **状态** | 待开发 |

---

## 一、需求背景与目标

### 1.1 业务背景

用户完成购买并确认收货后，缺乏反馈渠道，导致：
- 潜在买家无法了解真实商品质量
- 商家无法获得用户反馈以改进商品
- 平台缺少 UGC 内容，降低用户粘性

### 1.2 迭代目标

允许用户对已完成订单中的商品提交星级评分和文字评价，并在商品详情页展示评价列表及统计信息，提升购物决策效率。

### 1.3 范围说明

| 本期包含 | 本期不包含 |
|---------|-----------|
| 发布评价（文字 + 星级） | 卖家回复评价 |
| 查看商品评价列表 | 评价点赞/举报 |
| 查看我的评价 | 图片上传（仅存 URL） |
| 删除自己的评价 | 评价审核机制 |

---

## 二、功能清单（User Stories）

| # | 作为 | 我希望 | 以便 | 优先级 | 验收标准 |
|---|------|--------|------|--------|---------|
| US-01 | 买家 | 对已收货订单的商品提交评价（1-5星 + 文字内容） | 分享真实购物体验 | **P0** | 订单状态=已完成时可评价；同订单同商品只能评价一次 |
| US-02 | 访客/买家 | 分页查看某商品的所有评价（含昵称、星级、内容、时间） | 购买前参考他人意见 | **P0** | 无需登录可查看；按时间倒序分页展示 |
| US-03 | 买家 | 查看自己发布的所有评价记录 | 管理自己的评价内容 | **P1** | 登录后可查看；含对应商品名称和图片 |
| US-04 | 买家 | 删除自己发布的评价 | 撤回不想公开的评价 | **P1** | 只能删除自己的评价；删除后同步更新商品评分 |

> P0=必须实现，P1=应该实现，P2=可推迟至下个迭代

---

## 三、接口设计

### 3.1 接口总览

| 方法 | 路径 | 描述 | 认证 | Controller |
|------|------|------|------|------------|
| POST | /api/review | 发布评价 | **是** | ReviewController |
| GET | /api/review/product/{productId} | 商品评价分页列表 | 否 | ReviewController |
| GET | /api/review/my | 我的评价列表 | **是** | ReviewController |
| DELETE | /api/review/{reviewId} | 删除评价 | **是** | ReviewController |

---

### 3.2 接口详细说明

#### POST /api/review — 发布评价

- **认证**：需要 Bearer Token
- **请求体**：

```json
{
  "orderId":   1,           // Long，订单ID（必填）
  "productId": 2,           // Long，商品ID（必填）
  "rating":    5,           // Integer，1-5星（必填）
  "content":   "质量很好",  // String，评价内容，1-500字（必填）
  "images":    "url1,url2"  // String，评价图片URL逗号分隔（可选）
}
```

- **业务校验**：
  1. 订单必须属于当前登录用户
  2. 订单状态必须为 `3`（已完成/确认收货）
  3. 同一订单同一商品只能评价一次（返回 `REVIEW_ALREADY_EXIST`）

- **成功响应**：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 10,
    "userId": 5,
    "nickname": "张三",
    "avatar": "http://...",
    "productId": 2,
    "productName": "iPhone 15",
    "productImage": "http://...",
    "rating": 5,
    "content": "质量很好",
    "images": "url1,url2",
    "createTime": "2026-03-23 10:00:00"
  }
}
```

- **副作用**：发布成功后自动重新计算并更新 `mall_product.rating_score` 和 `mall_product.rating_count`

---

#### GET /api/review/product/{productId} — 商品评价分页列表

- **认证**：无需
- **路径参数**：`productId` — 商品ID
- **查询参数**：

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| pageNum | Integer | 1 | 页码 |
| pageSize | Integer | 10 | 每页数量 |

- **成功响应**：

```json
{
  "code": 200,
  "data": {
    "total": 28,
    "pages": 3,
    "current": 1,
    "records": [
      {
        "id": 10,
        "userId": 5,
        "nickname": "张三",
        "avatar": "http://...",
        "productId": 2,
        "rating": 5,
        "content": "质量很好",
        "images": "url1,url2",
        "createTime": "2026-03-23 10:00:00"
      }
    ]
  }
}
```

---

#### GET /api/review/my — 我的评价列表

- **认证**：需要 Bearer Token
- **查询参数**：`pageNum`（默认1）、`pageSize`（默认10）
- **成功响应**：同商品评价列表，额外包含 `productName`、`productImage` 字段

---

#### DELETE /api/review/{reviewId} — 删除评价

- **认证**：需要 Bearer Token
- **路径参数**：`reviewId` — 评价ID
- **业务校验**：评价必须属于当前用户（否则返回 `FORBIDDEN`）
- **副作用**：删除后自动重新计算并更新商品平均评分
- **成功响应**：

```json
{ "code": 200, "message": "success", "data": null }
```

---

## 四、数据模型设计

### 4.1 新增表：`mall_review`（商品评价表）

```sql
CREATE TABLE mall_review (
  id           BIGINT        AUTO_INCREMENT PRIMARY KEY COMMENT '评价ID',
  user_id      BIGINT        NOT NULL                  COMMENT '用户ID',
  order_id     BIGINT        NOT NULL                  COMMENT '订单ID',
  product_id   BIGINT        NOT NULL                  COMMENT '商品ID',
  rating       TINYINT       NOT NULL DEFAULT 5         COMMENT '评分 1-5星',
  content      VARCHAR(500)  NOT NULL                  COMMENT '评价内容',
  images       VARCHAR(1000)                           COMMENT '评价图片URL，逗号分隔',
  create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP         COMMENT '创建时间',
  update_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
                             ON UPDATE CURRENT_TIMESTAMP                COMMENT '更新时间',
  deleted      TINYINT(1)    NOT NULL DEFAULT 0         COMMENT '逻辑删除 0=正常 1=删除',
  UNIQUE KEY uk_order_product (order_id, product_id)   COMMENT '同订单同商品只能评价一次'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价表';
```

**字段说明**：

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 评价ID |
| user_id | BIGINT | NOT NULL | 评价用户ID，关联 mall_user.id |
| order_id | BIGINT | NOT NULL | 所属订单ID，关联 mall_order.id |
| product_id | BIGINT | NOT NULL | 商品ID，关联 mall_product.id |
| rating | TINYINT | NOT NULL, DEFAULT 5 | 星级 1-5 |
| content | VARCHAR(500) | NOT NULL | 评价正文 |
| images | VARCHAR(1000) | NULL | 图片URL，逗号分隔，最多5张 |
| create_time | DATETIME | NOT NULL | 创建时间 |
| update_time | DATETIME | NOT NULL | 更新时间 |
| deleted | TINYINT(1) | NOT NULL, DEFAULT 0 | 逻辑删除标记 |

**唯一索引**：`uk_order_product(order_id, product_id)` — 防止重复评价

---

### 4.2 修改表：`mall_product`（商品表）

```sql
ALTER TABLE mall_product
  ADD COLUMN rating_score DECIMAL(2,1) NOT NULL DEFAULT 0.0 COMMENT '平均评分(0.0-5.0)',
  ADD COLUMN rating_count INT          NOT NULL DEFAULT 0   COMMENT '评价总数';
```

**更新时机**：每次发布或删除评价后，执行以下 SQL 同步更新：

```sql
UPDATE mall_product
SET rating_score = (SELECT IFNULL(AVG(rating), 0) FROM mall_review
                    WHERE product_id = #{productId} AND deleted = 0),
    rating_count = (SELECT COUNT(*) FROM mall_review
                    WHERE product_id = #{productId} AND deleted = 0)
WHERE id = #{productId};
```

---

## 五、代码结构设计

### 5.1 新增文件清单

```
com.mall
├── entity/
│   └── Review.java                       # 评价实体
├── dto/
│   └── ReviewAddDTO.java                 # 发布评价请求 DTO
├── vo/
│   └── ReviewVO.java                     # 评价响应 VO
├── mapper/
│   ├── ReviewMapper.java                 # Mapper 接口
│   └── resources/mapper/ReviewMapper.xml # 联表查询 XML
├── service/
│   ├── ReviewService.java                # Service 接口
│   └── impl/ReviewServiceImpl.java       # Service 实现
└── controller/
    └── ReviewController.java             # REST 控制器
```

### 5.2 修改文件清单

| 文件 | 变更内容 |
|------|---------|
| `common/ResultCode.java` | 新增 `REVIEW_ALREADY_EXIST=4001`、`REVIEW_NOT_EXIST=4002`、`ORDER_NOT_COMPLETED=4003` |
| `config/WebMvcConfig.java` | 放行 `/review/product/**` 路径（无需认证） |
| `resources/db/init.sql` | 追加建表 SQL 和字段变更 SQL |

---

## 六、技术方案说明

### 6.1 评分更新策略

采用**同步更新**方式：在 `ReviewServiceImpl` 的 `addReview()` 和 `deleteReview()` 方法中，业务操作完成后立即调用 `ProductMapper` 执行评分重算 SQL。

优点：实现简单，数据强一致  
缺点：高并发下有性能瓶颈（Sprint 3 可改为异步更新）

### 6.2 联表查询

`ReviewVO` 需要关联 `mall_user`（取 nickname、avatar）和 `mall_product`（取 name、main_image），通过 `ReviewMapper.xml` 编写 LEFT JOIN 查询实现，避免 N+1 问题。

### 6.3 新增错误码

| 错误码 | 常量名 | 含义 |
|--------|--------|------|
| 4001 | REVIEW_ALREADY_EXIST | 该订单商品已评价 |
| 4002 | REVIEW_NOT_EXIST | 评价不存在 |
| 4003 | ORDER_NOT_COMPLETED | 订单未完成，不能评价 |

### 6.4 依赖变更

无新增 Maven 依赖，复用现有技术栈。

---

## 七、迭代任务拆解

```
Sprint 2 - 商品评价模块
估时：3 人天

Task-01  [ ] 数据库变更：init.sql 追加建表 + ALTER TABLE（0.5h）
Task-02  [ ] Entity：Review.java（0.5h）
Task-03  [ ] DTO + VO：ReviewAddDTO.java、ReviewVO.java（0.5h）
Task-04  [ ] ResultCode 新增评价错误码（0.25h）
Task-05  [ ] Mapper：ReviewMapper.java + ReviewMapper.xml 联表查询（1h）
Task-06  [ ] Service：ReviewService.java + ReviewServiceImpl.java（2h）
Task-07  [ ] Controller：ReviewController.java（含 Swagger 注解）（1h）
Task-08  [ ] WebMvcConfig 放行路径（0.25h）
Task-09  [ ] 重新打包启动，curl 验证全部接口（0.5h）

总计：~6.5h ≈ 1 人天
```

---

## 八、验收标准

| 场景 | 预期结果 |
|------|---------|
| 已完成订单的买家发布评价 | 返回 200，评价入库，商品评分更新 |
| 对同一商品重复评价 | 返回 4001 REVIEW_ALREADY_EXIST |
| 订单未完成时发布评价 | 返回 4003 ORDER_NOT_COMPLETED |
| 未登录查看商品评价 | 返回 200，分页评价列表 |
| 登录后查看我的评价 | 返回 200，含商品名称和图片 |
| 删除他人评价 | 返回 403 FORBIDDEN |
| 删除自己的评价 | 返回 200，商品评分重新计算 |

---

## 九、风险与注意事项

| # | 风险 | 影响 | 处理方案 |
|---|------|------|---------|
| R1 | `mall_product` 表 ALTER TABLE 在数据量大时锁表 | 中 | 测试环境直接执行；生产环境使用 pt-online-schema-change |
| R2 | 评分并发更新导致数据不一致 | 低 | 本期忽略，Sprint 3 可加乐观锁或异步队列 |
| R3 | 评价图片 URL 有效性无法校验 | 低 | 本期只做存储，不做校验；后续接入 CDN 时处理 |
