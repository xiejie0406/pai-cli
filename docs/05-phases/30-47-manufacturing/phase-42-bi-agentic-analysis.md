# 第 42 期开发任务：多步骤经营分析 Agent

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. `AGENTS.md` 与工程手册
> 2. 第 41 期与 BI PRD
> 3. 现有 `ToolRegistry` 和 Agent 实现
>
> **执行原则**：
> - Agent 规划分析步骤并调用确定性工具
> - 结论必须由 MetricSnapshot 或结构化统计支持

---

## 1. 目标与产出物

**目标**：完成 `质量确认 -> 总览 -> 趋势 -> 分组 -> Top N -> 异常 -> 限制说明` 的经营分析 Workflow。

最终交付：分析意图、工具集、多步骤 Workflow、结构化发现、Evidence、异常与假设、分析中间 Artifact。

**明确不做**：自然语言任意 SQL、预测模型、自动经营决策、无依据因果结论、复杂图表编辑器。

---

## 2. 关键技术决策

- 工具返回表格和统计 JSON，LLM 不接收无法审计的预计算文本。
- 每条发现包含指标、维度、时间范围、比较基准、Evidence 和限制。
- “相关”不能写成“因果”；样本不足或口径冲突必须显式降级。
- Workflow 允许用户选择总览、报价、交付或产能主题，但共用指标层。

---

## 3. 模块拆分

```text
business/bi/tool/      Overview、Trend、Group、TopN、Anomaly tools
business/bi/workflow/  BiAnalysisWorkflow
business/bi/evidence/  InsightEvidenceBuilder
resources/prompts/bi/  analysis-v1.md
```

---

## 4. 实现步骤

### Day 1：分析意图和工具契约

定义主题、维度、时间和输出 schema。

**验收**：不支持的指标或维度明确拒绝。

### Day 2：总览、趋势和分组工具

实现确定性统计并输出来源字段。

**验收**：工具结果与第 41 期快照一致。

### Day 3：Top N 和异常工具

实现排序、波动和阈值异常，说明样本限制。

**验收**：小样本不会生成夸大结论。

### Day 4：Agent Workflow 和 Evidence

根据分析目标选择工具、组织发现并记录步骤。

**验收**：每条核心发现至少关联一个统计 Evidence。

### Day 5：错误路径和测试

覆盖工具失败、指标缺失、空数据和口径冲突。

**验收**：失败时输出缺口，不生成虚假报告。

---

## 5. 测试方案

### 5.1 单元测试

各分析工具、Workflow 选择、Evidence、空数据、小样本和口径冲突。

### 5.2 手测清单

报价经营分析、排产交付分析、空数据和指标冲突。

**完成标准**：针对性测试全绿 + 结论可逐条复算。

---

## 6. 文档联动

- [ ] BI PRD 分析类型和 Evidence 规则。
- [ ] Prompt 版本只作为实现资产，不单设管理项目。

---

## 7. 执行细化、失败路径与回滚

### 7.1 方案取舍

| 决策 | 采用方案 | 放弃方案及原因 |
|------|----------|----------------|
| 分析流程 | 问题分类→指标查询→分解→验证→结论 | 模型直接写结论缺少计算和验证链 |
| 计算 | 语义层/确定性工具 | LLM 心算不能作为经营依据 |
| Evidence | 指标、切片、时间窗、事实 lineage | 只引用文档不能支撑量化结论 |
| 异常 | 规则/统计检测，Agent 解释 | 纯语言判断阈值不稳定 |

### 7.2 每日执行清单与测试

- **Day 1 目标**：分类趋势、对比、构成、异常、归因问题并校验时间范围。
- **Day 2 目标**：把自然语言映射到允许的指标、维度、筛选和粒度，禁止任意 SQL。
- **Day 3 目标**：实现同比/环比、贡献度、Top N 和异常分解工具。
- **Day 4 目标**：生成“结论—数值—Evidence—限制—建议”结构化分析。
- **Day 5 目标**：覆盖无数据、坏数据、口径歧义、工具失败和低样本路径。

`BiQuestionParserTest` 不少于 12 个、`BiAnalysisWorkflowTest` 不少于 16 个、`BiDiagnosticToolTest` 不少于 14 个、`BiConclusionValidatorTest` 不少于 10 个。验收：`mvn test -Dtest=BiQuestionParserTest,BiAnalysisWorkflowTest,BiDiagnosticToolTest,BiConclusionValidatorTest -DskipTests=false`。

数据质量阻塞或口径歧义时只返回待确认问题；Prompt/分析版本可回退，既有报告保持原版本可复核。
