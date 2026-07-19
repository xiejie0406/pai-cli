# 第 44 期开发任务：飞书 Connector 与业务入口

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. `AGENTS.md` 与工程手册
> 2. 飞书/RPA PRD
> 3. `McpServerManager.java`、`ToolRegistry.java`、`HitlToolRegistry.java`
>
> **执行原则**：
> - 优先 OpenAPI/官方 Java SDK，测试使用 Mock transport
> - 凭证不得写入仓库，写操作受 HITL 和审计约束

---

## 1. 目标与产出物

**目标**：让飞书多维表格和消息事件成为制造业工作台的真实业务入口，支持读取询价/订单、写回状态和触发 Case。

最终交付：自建应用配置、token provider、Bitable 查询/新增/更新工具、消息事件长连接、字段映射、Mock transport、幂等和错误诊断。

**明确不做**：商店应用、多租户 OAuth、真实生产数据、绕过权限、浏览器操作飞书页面、自动高风险写入。

---

## 2. 关键技术决策

- P0 使用测试企业自建应用和 `tenant_access_token`；OAuth 留后续。
- Connector 接口与飞书 SDK 隔离，单元测试使用 in-memory/Mock HTTP。
- 飞书记录保存 `case_id` 和 `client_token`，事件去重避免重复建 Case。
- API scope、目标表和允许写字段最小化配置。

---

## 3. 模块拆分

```text
integration/feishu/auth/       TokenProvider
integration/feishu/bitable/    BitableClient、FieldMapper
integration/feishu/event/      EventConsumer、Deduplicator
integration/feishu/tool/       Tool Adapter
src/test/.../feishu/            Mock transport 测试
```

---

## 4. 实现步骤

### Day 1：配置与鉴权抽象

定义环境变量、token 缓存、失效刷新和敏感日志规则。

**验收**：Mock token 可刷新；日志不出现 app secret 或完整 token。

### Day 2：Bitable 读取与字段映射

读取询价、订单和状态，校验字段类型并映射业务对象。

**验收**：飞书 mock 记录能创建/关联正确 BusinessCase。

### Day 3：Bitable 写回工具

更新 Case 状态、Artifact 链接、风险和审批结果；纳入 HITL/Audit。

**验收**：重复写入不产生重复记录，越权字段被拒绝。

### Day 4：事件长连接

接收消息或记录事件，验证来源、去重并触发后台任务。

**验收**：相同 event_id 重放只触发一次 Case。

### Day 5：诊断、测试与条件手测

覆盖权限不足、限流、token 失效、字段变化和网络失败。

**验收**：无真实凭证时自动测试可运行；有测试企业时完成只读和受控写回手测。

---

## 5. 测试方案

### 5.1 单元测试

token 缓存、字段映射、事件去重、幂等、403、429、超时和敏感信息过滤。

### 5.2 集成与手测

真实飞书测试使用环境变量和条件测试；验证读取询价、写回草稿状态和重复事件。

**完成标准**：Mock 测试全绿；真实环境未配置时明确记录“未验证”，不得声称通过。

---

## 6. 文档联动

- [ ] `.env.example` 仅放变量名和说明。
- [ ] 飞书权限、测试企业、字段映射和回滚说明。

---

## 7. 执行细化、失败路径与回滚

### 7.1 方案取舍

| 决策 | 采用方案 | 放弃方案及原因 |
|------|----------|----------------|
| 接口 | 飞书官方 API + adapter + mock transport | UI 自动化优先稳定性差；业务层直调 SDK 难测试 |
| 身份 | 最小权限、显式 user/bot 身份 | 超范围权限和身份混用增加风险 |
| 入站 | 映射到 BusinessCase 并保留 external_id | 复制成独立数据链会失去全局追踪 |
| 幂等 | tenant/resource/event/version 组合键 | 仅依赖回调次数会重复建 Case |

### 7.2 每日执行清单与测试

- **Day 1 目标**：冻结多维表格/文档/消息的最小权限矩阵和配置错误提示。
- **Day 2 目标**：实现 connector interface、官方 API adapter、mock transport 和限流重试。
- **Day 3 目标**：实现外部记录到 `RQ-001` 字段映射、幂等和来源 Evidence。
- **Day 4 目标**：处理 token 失效、403、429、超时、重复事件和字段变化。
- **Day 5 目标**：Mock 全量验收；有测试企业时才做条件集成验证。

`FeishuConnectorTest` 不少于 14 个、`FeishuCaseMapperTest` 不少于 12 个、`FeishuRetryPolicyTest` 不少于 8 个。验收：`mvn test -Dtest=FeishuConnectorTest,FeishuCaseMapperTest,FeishuRetryPolicyTest -DskipTests=false`。

外部不可用时本地 Case 保留并标记同步失败；禁用 connector 即可回滚，不删除外部或本地业务数据。
