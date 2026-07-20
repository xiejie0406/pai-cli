# 第 45 期开发任务：飞书审批、文档与通知闭环

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. `AGENTS.md` 与工程手册
> 2. 第 44 期文档
> 3. 报价、排产、BI 和飞书/RPA PRD
>
> **执行原则**：
> - 复用已有业务结果，不另造飞书 Demo
> - 审批与通知必须可追溯、可去重、可安全失败

---

## 1. 目标与产出物

**目标**：把报价审批、排产确认和 BI 周报接入飞书文档、机器人通知和人工审批，形成真实协作闭环。

最终交付：飞书文档 Artifact、消息/卡片通知、审批提交与结果同步、Case 状态写回、失败重试和审计。

**明确不做**：自动同意审批、全公司广播、真实客户承诺、复杂多人会签设计器、替代 PaiCLI 策略层。

---

## 2. 关键技术决策

- 飞书审批是业务复核入口；PathGuard/CommandGuard 等策略拒绝仍优先，不能被飞书批准绕过。
- 文档内容来自已评测 Artifact，不直接把未验证 LLM 文本发布到飞书。
- 消息使用业务幂等键，重试不得重复通知。
- 无原生审批权限时允许降级为飞书通知 + PaiCLI Workbench 审批，但必须标记降级模式。

---

## 3. 模块拆分

```text
integration/feishu/doc/         FeishuDocumentPublisher
integration/feishu/im/          NotificationService
integration/feishu/approval/    ApprovalGateway、ApprovalEventHandler
integration/feishu/workflow/    Quote、Scheduling、BI adapters
```

---

## 4. 实现步骤

### Day 1：飞书文档 Artifact

发布报价单、排产风险报告和 BI 周报，保存 document token/link。

**验收**：文档内容与本地 Artifact 一致并关联 Case。

### Day 2：机器人通知

发送待审批、风险和完成通知，包含最小必要信息和 Workbench 链接。

**验收**：重复调用只产生一条业务通知。

### Day 3：报价审批闭环

提交低毛利报价复核并同步批准/拒绝结果。

**验收**：批准前客户正式版不可发布，拒绝后 Case 状态正确。

### Day 4：排产确认与 BI 周报

复用同一 Gateway 接入计划确认和报告通知。

**验收**：三个项目不复制鉴权、重试和审计代码。

### Day 5：失败、降级和测试

覆盖权限不足、审批超时、文档限流、消息失败和回调重复。

**验收**：失败不会造成错误业务状态，用户能看到重试/人工处理建议。

---

## 5. 测试方案

### 5.1 单元测试

Artifact 映射、审批状态、通知幂等、降级模式、回调去重和敏感字段过滤。

### 5.2 条件手测

测试企业中验证一条报价审批、排产确认和 BI 文档通知；无凭证时使用 Mock。

**完成标准**：Mock 测试全绿 + 条件手测结果如实记录。

---

## 6. 文档联动

- [ ] 飞书权限矩阵、降级策略和用户操作指南。
- [ ] 报价/排产/BI PRD 的飞书入口。

---

## 7. 执行细化、失败路径与回滚

### 7.1 方案取舍

| 决策 | 采用方案 | 放弃方案及原因 |
|------|----------|----------------|
| 审批 | 本地 ReviewItem 为业务真源，飞书保存映射 | 只依赖飞书状态会使离线恢复困难 |
| 文档 | 模板化生成并回写 external URL | Agent 自由生成格式不稳定 |
| 通知 | 事务外 outbox + 幂等发送 | 主事务内直发会因网络失败回滚业务结果 |
| 降级 | 审批失败保持 pending，通知失败可重试 | 外部失败时自动批准违反安全边界 |

### 7.2 每日执行清单与测试

- **Day 1 目标**：定义 ReviewItem 与飞书 approval instance 的双向状态映射。
- **Day 2 目标**：实现报价/排产审批创建、回调验签、重复回调和过期处理。
- **Day 3 目标**：生成报价单/排产方案/BI 报告文档并登记 Artifact。
- **Day 4 目标**：通过 outbox 发送成功、失败和待审批通知，支持重试与死信。
- **Day 5 目标**：Mock 覆盖全路径；真实环境验证结果必须如实记录。

`FeishuApprovalBridgeTest` 不少于 16 个、`FeishuDocumentPublisherTest` 不少于 10 个、`NotificationOutboxTest` 不少于 12 个。验收：`mvn test -Dtest=FeishuApprovalBridgeTest,FeishuDocumentPublisherTest,NotificationOutboxTest -DskipTests=false`。

飞书不可用时审批保持 pending；禁用 bridge 后回到本地 HITL；已创建外部文档和审批不自动删除。
