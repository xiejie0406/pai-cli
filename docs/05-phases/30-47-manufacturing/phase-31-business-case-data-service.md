# 第 31 期开发任务：BusinessCase 数据服务与轻量 ERP 状态流

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. 仓库根的 `AGENTS.md`、`docs/specs/feature-spec.md`、`docs/specs/architecture-spec.md` 与 `docs/specs/development-spec.md`
> 2. `phase-30-manufacturing-ai-workbench-product.md`（同目录）
> 3. `docs/00-product/prd-intelligent-erp-workbench.md`
> 4. `RuntimeApiServer.java`、`RuntimeThreadStore.java` 和现有 Runtime API 测试
>
> **执行原则**：
> - 严格按 Day 1 → Day 5 推进，每日针对性测试通过后再进入下一日
> - 只实现五个项目需要的最小业务数据，不建设通用 ERP CRUD 平台
> - Controller、Agent 和工具不得绕过 Service 直接改变业务状态
> - 金额、数量、日期、状态转换和幂等判断使用确定性代码并留下审计记录

---

## 1. 目标与产出物

**目标**：建立五个项目共享的 `BusinessCase` 数据服务，使询价、报价、订单、排产、BI 和外部写回使用同一主键、状态语义、持久化边界和审计方式。

最终交付：

- `BusinessCase`、`CustomerRequest`、`Quote`、`SalesOrder`、`ProductionPlan` 等最小领域模型
- Case、报价、订单和计划的合法状态转换表及统一错误模型
- SQLite 业务 schema、迁移入口、Repository 和事务边界
- `BusinessCaseService`、`StateTransitionService` 和幂等操作服务
- Case 列表、详情、创建、状态转换、关联对象查询的 Runtime API
- `RQ-001` seed loader，重复加载不产生重复数据
- 状态变化、审批结果和关键业务写入的审计记录
- 参数错误、非法转换、重复请求、并发冲突、数据库异常和未授权请求的确定性响应

**明确不做**：

- 不引入通用 ORM 或重新抽象现有 Runtime 存储层
- 不实现采购、应收应付、总账、仓库流水和生产报工全流程
- 不实现多租户、复杂 RBAC、企业级主数据治理和数据库迁移平台
- 不允许 Agent 直接执行 SQL 或把任意 JSON 塞入 Runtime 事件表充当业务存储
- 不改变现有 `/api/runtime/*` 行为；新增接口必须使用独立业务路径并保持 API Key/CORS 约定

---

## 2. 关键技术决策

### 2.1 复用 SQLite 基础设施，但隔离业务表和 Runtime 表

**为什么选该方案**：

- 延续当前单机 CLI/Runtime 的部署模型，不引入额外数据库依赖
- 业务数据可通过关系约束和事务保证一致性
- Repository 隔离后，可在未来迁移数据库而不影响 Runtime 事件模型

**备选方案及放弃原因：**

| 方案 | 放弃原因 |
|------|----------|
| 把业务对象序列化到 Runtime 事件表 | 查询、约束和迁移困难，运行事件与业务事实职责混乱 |
| 为业务层引入 PostgreSQL | 增加部署和测试依赖，不适合当前单机 MVP |
| 仅保存 JSON 文件 | 并发写、事务、索引和引用完整性难以保证 |

### 2.2 所有状态变化必须经过 Service

**为什么选该方案**：

- 可集中校验合法转换、前置字段、操作者和审批条件
- 可在同一事务中写业务数据与审计记录
- 避免 API、Agent、种子脚本出现不同状态规则

**备选方案及放弃原因：**

| 方案 | 放弃原因 |
|------|----------|
| Controller 直接调用 Repository | 规则散落，难以复用和测试 |
| 数据库 Trigger 维护全部规则 | 业务错误难以转成清晰 API 响应，Java 测试可读性差 |
| 由 LLM 判断能否转换 | 非确定性且不可审计，不适用于业务状态 |

### 2.3 写操作使用业务幂等键

写操作使用 `case_id + operation + client_token` 形成幂等键；同一键、同一请求体返回原结果，同一键但不同请求体返回冲突。

**为什么选该方案**：SSE 重连、前端重复点击和 Agent 重试都可能重复提交；幂等键能避免生成两张订单或两次发布记录。

**备选方案及放弃原因：**

| 方案 | 放弃原因 |
|------|----------|
| 只依赖前端禁用按钮 | 无法覆盖网络重试和并发调用 |
| 每次请求都创建新版本 | 对查询可行，但对订单创建和外部写回会产生业务重复 |
| 只按请求体 Hash 去重 | 无法表达用户确实要再次执行同一内容的情况 |

### 2.4 API 使用资源语义和统一错误信封

建议新增 `/api/business/cases` 资源路径，错误响应至少包含 `code`、`message`、`request_id` 和可选 `details`，不得回传堆栈、SQL 或敏感配置。

---

## 3. 模块拆分

```text
src/main/java/com/paicli/business/
├── model/
│   ├── BusinessCase.java              Case 聚合根、当前阶段和版本号
│   ├── CustomerRequest.java           询价输入和客户约束
│   ├── Quote.java                     报价版本、金额、毛利和状态
│   ├── SalesOrder.java                已确认订单及来源报价
│   ├── ProductionPlan.java            排产方案摘要及发布状态
│   └── BusinessAuditRecord.java       业务变更前后值、操作者和原因
├── repository/
│   ├── BusinessSchema.java            建表、版本检查和向前迁移
│   ├── BusinessCaseRepository.java    Case 聚合读写接口
│   └── SQLiteBusinessCaseRepository.java SQLite 实现和事务控制
├── service/
│   ├── BusinessCaseService.java       创建、查询和关联对象编排
│   ├── StateTransitionService.java    合法转换与前置条件校验
│   └── IdempotencyService.java        幂等键登记、重放和冲突判断
├── api/
│   ├── BusinessCaseApiHandler.java    HTTP 参数解析与响应映射
│   └── BusinessApiErrorMapper.java    领域异常到安全错误信封的映射
└── seed/
    └── GoldenCaseSeedLoader.java      幂等加载 RQ-001 样例

src/test/java/com/paicli/business/
├── BusinessCaseStateMachineTest.java
├── SQLiteBusinessCaseRepositoryTest.java
├── BusinessCaseServiceTest.java
├── IdempotencyServiceTest.java
├── GoldenCaseSeedLoaderTest.java
└── BusinessCaseApiTest.java
```

### 3.1 最小 API 契约

| 方法与路径 | 用途 | 成功结果 | 主要失败 |
|------------|------|----------|----------|
| `GET /api/business/cases` | 分页查询 Case | `200` + 摘要列表 | 参数错误 `400` |
| `POST /api/business/cases` | 创建询价 Case | `201` + Case | 未授权 `401`、重复冲突 `409` |
| `GET /api/business/cases/{id}` | 查询聚合详情 | `200` + 关联摘要 | 不存在 `404` |
| `POST /api/business/cases/{id}/transitions` | 执行状态转换 | `200` + 新状态 | 非法转换 `409` |
| `GET /api/business/cases/{id}/audit` | 查询审计记录 | `200` + 有序记录 | 不存在 `404` |

---

## 4. 实现步骤

### Day 1：领域模型、校验与状态机

**目标**：先用纯 Java 固化业务语义，不依赖数据库和 HTTP。

1. 实现领域对象、枚举和值对象，金额使用 `BigDecimal`，时间使用明确时区类型。
2. 定义 Case、Quote、Order、ProductionPlan 的状态转换表。
3. 为每个转换校验必填字段、来源状态、操作者和原因。
4. 定义 `BusinessValidationException`、`IllegalBusinessTransitionException` 和 `BusinessConflictException`。
5. 保证失败转换不修改原对象版本和状态。

**验收**：`mvn test -Dtest=BusinessCaseStateMachineTest -DskipTests=false` → 不少于 12 个用例通过，覆盖合法转换、非法跨级、缺字段、终态重复操作和对象未变更。

### Day 2：SQLite schema、Repository 与 seed

**目标**：实现可事务化、可重复初始化、可按 Case 聚合读取的持久化层。

1. 设计业务表、外键、唯一键、版本号和审计表；表名与 Runtime 表明确隔离。
2. 实现 schema 版本检查和向前迁移，数据库较新时拒绝启动而不是破坏数据。
3. 实现 Case 聚合保存、按 ID 查询、分页列表和审计追加。
4. 使用事务保证业务写入与审计记录同时成功或同时回滚。
5. 实现 `RQ-001` seed loader，重复执行应返回已存在结果。

**验收**：`mvn test -Dtest=SQLiteBusinessCaseRepositoryTest,GoldenCaseSeedLoaderTest -DskipTests=false` → 不少于 14 个用例通过，覆盖引用完整性、回滚、乐观冲突、分页、空库和重复 seed。

### Day 3：Service、幂等与并发冲突

**目标**：建立唯一业务写入口，并让重复请求和冲突产生可预测结果。

1. 实现 Case 创建、关联对象登记、状态转换和聚合查询。
2. 在 Service 内使用事务调用 Repository，不暴露连接或 SQL 给上层。
3. 登记 `client_token`、operation 和请求摘要；重放相同请求时返回原资源。
4. 相同 token 但不同请求体返回 `IDEMPOTENCY_CONFLICT`。
5. 使用版本号检测并发修改，冲突时不覆盖新数据。

**验收**：`mvn test -Dtest=BusinessCaseServiceTest,IdempotencyServiceTest -DskipTests=false` → 不少于 16 个用例通过，覆盖重放、token 冲突、并发版本冲突、审计操作者和事务失败。

### Day 4：Runtime API 集成与安全错误响应

**目标**：通过现有 Runtime Server 暴露业务资源，同时保持鉴权、CORS 和错误边界一致。

1. 在 `RuntimeApiServer` 组合新增业务 handler，不把业务逻辑写入路由层。
2. 实现列表、创建、详情、转换和审计接口。
3. 复用现有 API Key 和 CORS 策略；未授权请求不得进入 Service。
4. 对 JSON、路径参数、分页参数和 body 大小做边界校验。
5. 将领域异常映射为稳定错误码，内部异常记录日志但响应不泄漏堆栈和 SQL。

**验收**：`mvn test -Dtest=BusinessCaseApiTest -DskipTests=false` → 不少于 15 个用例通过，覆盖 `200/201/400/401/404/409/500`、CORS、非法 JSON、超大请求和错误脱敏。

### Day 5：全链路回归、字段字典与迁移说明

**目标**：证明 `RQ-001` 可从空库稳定建立和读取，并留下后续项目可依赖的契约。

1. 增加空库初始化 → seed → 查询 → 合法转换 → 审计查询的集成测试。
2. 验证数据库写失败时业务记录和审计记录均回滚。
3. 记录 schema 版本、字段含义、索引、唯一键和迁移/回滚限制。
4. 更新总 PRD 中领域字典和 API 契约，但不提前标记后续项目已交付。
5. 列出第 32～47 期允许依赖的稳定接口和禁止直接访问的内部类。

**验收**：`mvn test -Dtest=BusinessCaseStateMachineTest,SQLiteBusinessCaseRepositoryTest,BusinessCaseServiceTest,IdempotencyServiceTest,GoldenCaseSeedLoaderTest,BusinessCaseApiTest -DskipTests=false` → 全部通过；再按手测清单验证 API。

---

## 5. 测试方案

### 5.1 单元测试

- `BusinessCaseStateMachineTest`：不少于 12 个用例，覆盖所有合法边和典型非法边。
- `SQLiteBusinessCaseRepositoryTest`：不少于 10 个用例，使用临时/in-memory SQLite，覆盖 CRUD、关联查询、事务回滚和版本冲突。
- `BusinessCaseServiceTest`：不少于 10 个用例，覆盖校验、审计、权限上下文和异常传播。
- `IdempotencyServiceTest`：不少于 6 个用例，覆盖首次执行、相同重放、载荷冲突和失败后重试。
- `GoldenCaseSeedLoaderTest`：不少于 4 个用例，覆盖空库、重复加载、缺失文件和引用错误。
- `BusinessCaseApiTest`：不少于 15 个用例，覆盖鉴权、参数、状态码、CORS 和响应脱敏。

所有测试必须零真实外部依赖，不连接企业数据库或远程服务。

### 5.2 手测清单

1. 空数据库启动业务 API 并加载 `RQ-001` → 预期：只产生一条 Case，关联询价可读取。
2. 使用相同 `client_token` 两次创建同一对象 → 预期：返回同一资源，不新增第二条记录。
3. 使用相同 token 但修改请求体 → 预期：返回 `409 IDEMPOTENCY_CONFLICT`。
4. 尝试跳过必要阶段执行状态转换 → 预期：返回 `409 ILLEGAL_STATE_TRANSITION`，数据库状态不变。
5. 不带或携带错误 API Key 请求 → 预期：返回 `401`，响应不泄漏内部配置。
6. 模拟审计写入失败 → 预期：主业务写入同步回滚。

**完成标准**：上述 6 个测试类全部通过；手测逐条通过；如执行全量回归，使用 `mvn test -DskipTests=false`，结果记录在 commit message 正文。

---

## 6. 文档联动

本期完成后必须同步更新：

- [ ] `AGENTS.md`：只有代码实际交付后才把第 31 期标记为已完成
- [ ] `README.md`：补充已交付的 BusinessCase API 和本地存储边界
- [ ] `ROADMAP.md`：第 31 期状态及下一阶段前置条件
- [ ] 总 PRD：领域字典、状态机、错误码和稳定 API 契约
- [ ] 数据库变更说明：schema 版本、升级行为和备份/回滚方式
- [ ] `.env.example`：仅当新增配置项时补充示例，禁止写真实密钥

---

## 7. 兼容性、风险与回滚

- **兼容性**：新增 `/api/business/*` 路径，不改变现有 Runtime API；SQLite 新表不得与 Runtime 表重名。
- **主要风险**：schema 迁移损坏现有库、状态机过度抽象、幂等记录与业务事务不一致、错误响应泄密。
- **控制措施**：临时数据库测试、schema 版本门禁、Service 单入口、事务一致性和响应脱敏测试。
- **回滚方式**：部署前备份数据库；代码回滚时保留新增业务表，旧版本忽略它们；禁止自动执行破坏性降级迁移。
