# 第 35 期开发任务：报价风险、人工审批与业务 Artifact

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. `AGENTS.md` 与工程手册
> 2. 第 33-34 期与报价 PRD
> 3. 现有 HITL、Policy 与 Audit 实现
>
> **执行原则**：
> - 高风险报价只能生成草稿并进入复核
> - 策略拒绝不能被普通审批绕过

---

## 1. 目标与产出物

**目标**：识别低毛利、高金额、紧急交期、历史差异和数据缺口，生成可审批的内部报价单与客户版草稿。

最终交付：风险规则、审批状态、内部报价 Artifact、客户版草稿、审批理由、审计记录和状态写回。

**明确不做**：真实发送报价、合同价格承诺、多人审批流、永久权限 UI、自动批准高风险报价。

---

## 2. 关键技术决策

- 风险触发由确定性规则计算，LLM 只解释原因。
- 内部版显示成本、毛利和风险；客户版隐藏内部成本，审批前不可导出为正式版本。
- 业务审批复用统一 `ReviewItem`，但与工具 HITL 区分业务原因和工具风险。
- 状态转换和审批决定必须写 AuditLog，并关联 `case_id/run_id`。

---

## 3. 模块拆分

```text
business/quote/risk/      QuoteRiskEvaluator
business/quote/review/    QuoteReviewService
business/quote/artifact/  QuoteArtifactBuilder
frontend/                 QuoteRiskPanel、QuoteReviewCard、QuotePreview
```

---

## 4. 实现步骤

### Day 1：风险规则

实现毛利、金额、交期、历史差异和缺口检查。

**验收**：每个风险项有级别、规则、实际值、阈值和建议动作。

### Day 2：报价 Artifact

生成内部 Markdown、客户草稿 Markdown 和机器可读 JSON。

**验收**：三个产物金额一致，客户版不泄露内部成本。

### Day 3：业务审批状态

实现提交、同意、拒绝、补充信息和超时状态。

**验收**：未审批客户草稿不能进入 `approved` 或正式导出状态。

### Day 4：Workbench 复核卡

展示风险、依据、产物 diff 和审批动作；参数脱敏。

**验收**：主管可以从一张卡判断为什么需要审批。

### Day 5：审计与测试

覆盖批准、拒绝、并发审批、重复提交和策略拒绝。

**验收**：审批结果、操作者、时间和理由可追溯。

---

## 5. 测试方案

### 5.1 单元测试

风险边界、Artifact 一致性、审批状态机、并发/幂等和敏感字段过滤。

### 5.2 手测清单

1. 正常毛利报价 → 可进入普通复核。
2. 低毛利报价 → 强制复核，拒绝后不能导出客户正式版。

**完成标准**：针对性测试全绿 + 审计记录完整。

---

## 6. 文档联动

- [ ] 报价 PRD 风险阈值和审批状态。
- [ ] Artifact 模板及字段脱敏说明。

---

## 7. 执行细化、失败路径与回滚

### 7.1 方案取舍

| 决策 | 采用方案 | 不采用方案及原因 |
|------|----------|------------------|
| 风险规则 | 确定性阈值 + 可解释命中项 | 只让 LLM 判断风险不可复现 |
| 审批 | 复用 HITL，审批前后均审计 | 新建审批引擎重复建设；默认自动通过不安全 |
| 报价版本 | 审批对象绑定不可变版本 | 审批后原地修改会使批准内容与产物不一致 |
| 产物 | JSON 为真源，Markdown/导出为渲染结果 | 多格式各自计算会产生金额漂移 |

### 7.2 风险与审批契约

风险至少覆盖低毛利、超折扣、证据过期、关键字段低可信、异常交期和金额超权限。命中阻塞级风险时创建 `ReviewItem`，状态仅允许 `pending → approved/rejected/cancelled/expired`；批准必须记录审批人、时间、意见、报价版本和风险快照。

### 7.3 每日执行清单

- **Day 1 目标**：定义风险等级、阈值优先级和命中解释；边界值写成参数化测试。
- **Day 2 目标**：创建 ReviewItem、等待/恢复 Workflow，并保证重启后可继续。
- **Day 3 目标**：实现批准、拒绝、过期和取消；任何结果都追加审计而非覆盖历史。
- **Day 4 目标**：从同一 QuoteSnapshot 生成 JSON/Markdown；脱敏客户联系人和内部底价。
- **Day 5 目标**：联调工作台风险、审批、产物和状态；验证审批版本与导出版本一致。

### 7.4 精确测试与验收

- `QuoteRiskEvaluatorTest`：不少于 14 个用例；`QuoteApprovalServiceTest`：不少于 14 个用例。
- `QuoteArtifactRendererTest`：不少于 10 个用例；`QuoteApprovalRecoveryTest`：不少于 6 个用例。

验收命令：`mvn test -Dtest=QuoteRiskEvaluatorTest,QuoteApprovalServiceTest,QuoteArtifactRendererTest,QuoteApprovalRecoveryTest -DskipTests=false`。

### 7.5 失败与回滚

- 审批服务不可用 → 保持 `review_required`，绝不降级为自动批准。
- 导出失败 → 报价版本和审批结果保留，Artifact 标记 failed 并允许重试。
- 阈值版本异常时恢复旧配置；已审批版本不可重新解释或覆写。
