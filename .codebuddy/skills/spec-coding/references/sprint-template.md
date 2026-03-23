# 敏捷迭代 Spec 模板

## Sprint [N] - [迭代名称]

**迭代周期**：[开始日期] ~ [结束日期]  
**估时**：[X] 人天  
**目标**：[一句话描述本迭代业务目标]

---

## 一、需求概述

[2-3 句话描述业务背景和目标]

---

## 二、功能清单（User Stories）

| # | 作为 | 我希望 | 以便 | 优先级 |
|---|------|--------|------|--------|
| US-01 | 用户 | ... | ... | P0 |
| US-02 | 管理员 | ... | ... | P1 |

> P0=必须实现，P1=应该实现，P2=可以推迟

---

## 三、接口设计

### 新增接口

| 方法 | 路径 | 描述 | 认证 | Controller |
|------|------|------|------|------------|
| GET | /api/xxx/list | ... | 是 | XxxController |

#### [接口名称]
- **请求参数**：
  ```json
  {
    "field1": "string // 说明",
    "field2": 0       // 说明
  }
  ```
- **响应**：
  ```json
  {
    "code": 200,
    "data": { ... }
  }
  ```

### 修改接口
[列出有变更的现有接口]

---

## 四、数据模型变更

### 新增表：xxx

```sql
CREATE TABLE xxx (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
  user_id     BIGINT       NOT NULL COMMENT '用户ID',
  -- 业务字段
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted     TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '逻辑删除'
) COMMENT 'xxx表';
```

### 修改表：yyy
```sql
ALTER TABLE yyy ADD COLUMN new_field VARCHAR(64) COMMENT '新字段';
```

---

## 五、技术方案要点

- [关键技术决策1]
- [关键技术决策2]
- 新增依赖：`groupId:artifactId:version`

---

## 六、任务拆解

```
1. [ ] 数据库变更 SQL（建表/加字段）
2. [ ] Entity 实体类
3. [ ] DTO 请求类 / VO 响应类
4. [ ] Mapper 接口（+ XML，如需复杂查询）
5. [ ] Service 接口 + ServiceImpl 实现
6. [ ] Controller（含 Swagger 注解）
7. [ ] WebMvcConfig 更新（放行路径，如需）
8. [ ] 配置/集成（如有第三方依赖）
```

---

## 七、风险与注意事项

- [ ] [风险点1 - 处理方案]
- [ ] [风险点2 - 需用户决策的问题]

---

> **📋 Spec 已生成，请确认以上规格是否符合预期？**  
> **确认后输入"开始编码"，我将按计划逐项实现。**
