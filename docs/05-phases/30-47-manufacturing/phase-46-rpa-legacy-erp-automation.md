# 第 46 期开发任务：Legacy ERP 浏览器自动化与安全恢复

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. `AGENTS.md` 与工程手册
> 2. 第 44-45 期与飞书/RPA PRD
> 3. `BrowserSession`、`BrowserGuard`、`SensitivePagePolicy`
>
> **执行原则**：
> - API 优先，浏览器 RPA 只处理 Mock Legacy ERP
> - 所有写操作单步审批、可审计、可恢复

---

## 1. 目标与产出物

**目标**：演示从没有 API 的 Mock ERP 页面读取订单、写入飞书/工作台、经 Agent 处理后受控回填状态的最后一公里自动化。

最终交付：固定 RPA Workflow、页面快照定位、订单提取、状态回填、检查点、重试/恢复、审计、失败截图或快照和 Demo。

**明确不做**：通用 RPA 设计器、真实公司 ERP、验证码绕过、账号托管、批量无审批写入、依赖像素坐标的脆弱脚本。

---

## 2. 关键技术决策

- 只对显式配置的 Mock ERP URL 和页面模式运行，默认拒绝其他站点。
- 优先 DOM snapshot/语义定位，截图只用于失败证据，不作为主要解析方式。
- 读取和写回分离；写回前展示对象、旧值、新值并等待审批。
- 每个步骤保存 checkpoint 和幂等键，恢复时不重复已完成副作用。

---

## 3. 模块拆分

```text
integration/rpa/workflow/   LegacyErpWorkflow
integration/rpa/page/       PagePattern、OrderExtractor、StatusWriter
integration/rpa/recovery/   CheckpointStore、RetryPolicy
integration/rpa/audit/      RpaAuditFormatter
```

---

## 4. 实现步骤

### Day 1：Mock ERP 与页面契约

准备本地安全页面和固定订单样例，定义允许动作和 DOM 标识。

**验收**：仅允许目标页面，管理/敏感页面被 BrowserGuard 拦截。

### Day 2：订单读取

使用 snapshot 提取订单并映射 BusinessCase，记录页面来源。

**验收**：字段缺失或页面版本不匹配时停止，不错位读取。

### Day 3：受控状态回填

展示写回 diff，经 HITL 后更新状态并验证结果。

**验收**：拒绝审批不改变页面；批准后校验读取值等于目标值。

### Day 4：Checkpoint 与恢复

实现超时、页面刷新、浏览器断开和重复执行恢复。

**验收**：中途失败重启后不重复创建 Case 或重复回填。

### Day 5：审计、Bad Case 和 Demo

记录步骤、对象、审批、错误和失败快照。

**验收**：页面变化、登录失效、写回失败和重复任务均可解释。

---

## 5. 测试方案

### 5.1 单元测试

页面解析、允许 URL、写回 diff、checkpoint、幂等和重试策略使用 fixture/mock 隔离。

### 5.2 手测清单

正常读取、拒绝写回、批准写回、页面变化、浏览器断开和恢复。

**完成标准**：针对性测试全绿 + 手测逐条通过，不接真实 ERP。

---

## 6. 文档联动

- [ ] RPA 安全边界、支持页面和恢复说明。
- [ ] 明确“Browser automation fallback，不是通用 RPA 平台”。

---

## 7. 执行细化、失败路径与回滚

### 7.1 方案取舍

| 决策 | 采用方案 | 放弃方案及原因 |
|------|----------|----------------|
| 定位 | 稳定语义/属性定位 + 页面指纹 | 坐标点击和截图匹配脆弱 |
| 执行 | 预检→预览→人工批准→写入→回读验证 | 默认无人值守写生产系统风险过高 |
| 凭据 | 浏览器已有会话/安全配置，不落日志 | 文档或代码硬编码凭据违反安全红线 |
| 范围 | 一个模拟 legacy ERP 固定流程 | 通用 RPA 平台会失控且难保证可靠性 |

### 7.2 每日执行清单与测试

- **Day 1 目标**：建立本地模拟 ERP、页面指纹和允许写入字段白名单。
- **Day 2 目标**：实现登录态检查、导航、表单预填和 dry-run 截图/差异摘要。
- **Day 3 目标**：接入 HITL；批准后写入并回读核对关键字段。
- **Day 4 目标**：覆盖页面变化、元素缺失、会话过期、超时、部分写入和重复执行。
- **Day 5 目标**：生成执行回执 Artifact，含前后值、审批、步骤和失败恢复建议。

`RpaPageFingerprintTest`、`RpaWritePlanTest`、`RpaIdempotencyTest` 各不少于 10 个；浏览器流程必须有逐条手测。验收：`mvn test -Dtest=RpaPageFingerprintTest,RpaWritePlanTest,RpaIdempotencyTest -DskipTests=false`。

页面指纹不匹配立即停止；无法回读确认视为失败；回滚优先执行已定义补偿动作，不能保证补偿时明确要求人工处理。
