# 第 34 期开发任务：报价 Agent Workflow 与业务证据

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. `AGENTS.md` 与工程手册
> 2. 第 33 期与报价 PRD
> 3. 现有 RAG 与 `ToolRegistry` 实现
>
> **执行原则**：
> - Agent 负责解析、选择工具和解释
> - 报价数字必须来自第 33 期工具，关键结论必须带 Evidence

---

## 1. 目标与产出物

**目标**：完成 `解析询价 -> 检索规则/历史 -> 调用成本工具 -> 生成建议 -> 标记待补信息` 的报价 Workflow。

最终交付：报价 Workflow、结构化需求解析、规则与历史报价 Evidence、建议报价草稿、无来源/缺数据失败分支、运行事件。

**明确不做**：自由流程画布、自动审批、客户外发、向量数据库重写、全行业报价模板。

---

## 2. 关键技术决策

- Workflow 是报价业务步骤，不建设通用 DSL；步骤状态映射到第 32 期事件。
- Evidence 包含 `source_id`、文件/记录、字段或片段、可信级别和更新时间。
- 历史报价只作参考，不能覆盖当前成本和毛利规则。
- Prompt 使用版本化资源文件，但本期不建设 Prompt 管理 UI。

---

## 3. 模块拆分

```text
business/quote/workflow/ QuoteWorkflow、QuoteWorkflowStep
business/quote/evidence/ QuoteEvidenceResolver
resources/prompts/quote/ quote-analysis-v1.md
frontend/                 复用工作台 Timeline 与 Evidence 面板
```

---

## 4. 实现步骤

### Day 1：询价解析

把自然语言或表格行解析为 `QuoteInputDraft`，保留原字段和置信状态。

**验收**：数量、交期、特殊要求可解析；不确定字段进入待确认列表。

### Day 2：规则和历史 Evidence

检索报价规则、工艺说明和相似历史报价，生成稳定引用编号。

**验收**：每条规则结论可定位到文件片段或记录 ID。

### Day 3：Workflow 与成本工具

串联解析、Evidence、成本计算和建议生成；输出步骤事件。

**验收**：Agent 不直接生成数字，Tool Trace 中存在成本工具调用。

### Day 4：失败与待补信息

处理无规则、无历史、缺价格、工具失败和低可信来源。

**验收**：缺关键数据时停止在正确步骤，并生成待补清单。

### Day 5：前端联调和测试

在第 32 期 Workbench 展示步骤、工具和 Evidence。

**验收**：成功与失败 Case 都能解释 Agent 做了什么、依据是什么。

---

## 5. 测试方案

### 5.1 单元测试

解析器、Evidence 编号、Workflow 顺序、工具失败、无来源和 Prompt 缺变量。

### 5.2 手测清单

1. 正常询价 → 生成带依据的报价建议。
2. 模糊询价 → 只生成待补问题，不生成价格。

**完成标准**：针对性测试全绿 + Evidence 与 Artifact 一致。

---

## 6. 文档联动

- [ ] 报价 Workflow 图和 Evidence 约定。
- [ ] 第 32 期事件契约补报价步骤类型。

---

## 7. 执行细化、失败路径与回滚

### 7.1 方案取舍

| 决策 | 采用方案 | 不采用方案及原因 |
|------|----------|------------------|
| Workflow | 固定报价步骤编排 | 通用 DSL/画布增加大量平台工作且无业务增益 |
| Evidence | 稳定 ID + 来源位置 + 摘要 + 更新时间 | 只给 RAG 文本片段无法审计；历史报价不能覆盖当前规则 |
| 需求解析 | 结构化 Draft + 原文 + 置信状态 | 直接转最终 QuoteInput 会掩盖不确定字段 |
| Prompt | 版本化资源文件 | 内嵌字符串难审阅；Prompt 管理 UI 不属于本期 |

### 7.2 Workflow 契约

固定步骤为 `parse_request → resolve_evidence → calculate_cost → draft_recommendation → validate_output`。每一步输出 `started/completed/failed`；只有前三步均成功且不存在 blocking gap 时才能生成建议。Agent 不得把历史报价中的数字直接复制为本次价格。

### 7.3 每日执行清单

- **Day 1 目标**：解析数量、规格、交期、特殊工艺和商务条件；低置信字段进入 `confirmation_questions`。
- **Day 2 目标**：实现规则、工艺文档和历史记录三类 Evidence；去重并记录检索时间和可信级别。
- **Day 3 目标**：串联固定步骤和第 33 期工具；事件必须带 `case_id/run_id/step_id`。
- **Day 4 目标**：覆盖无规则、无历史、关键数据缺失、工具异常、Evidence 过期和低可信来源。
- **Day 5 目标**：在时间线、Evidence 和 Artifact 面板联调成功/失败两条路径。

### 7.4 精确测试与验收

- `QuoteRequestParserTest`：不少于 12 个用例；`QuoteEvidenceResolverTest`：不少于 10 个用例。
- `QuoteWorkflowTest`：不少于 16 个用例，覆盖步骤顺序、短路、工具失败、重试和事件终态。
- `QuotePromptContractTest`：不少于 6 个用例，覆盖变量缺失、版本和禁止模型生成金额。

验收命令：`mvn test -Dtest=QuoteRequestParserTest,QuoteEvidenceResolverTest,QuoteWorkflowTest,QuotePromptContractTest -DskipTests=false`。

### 7.5 失败与回滚

- 无历史报价不是阻塞错误；无当前成本依据是阻塞错误。
- Evidence 解析失败时保留已获得证据，但不得把运行标为成功。
- Prompt 新版本通过资源名切换；异常时恢复上一版本，不删除旧运行和 Evidence。
