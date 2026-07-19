# 第 43 期开发任务：经营驾驶舱、报告 Artifact 与评测

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. `AGENTS.md` 与工程手册
> 2. 第 32、41-42 期文档
> 3. BI PRD
>
> **执行原则**：
> - 驾驶舱展示可复核指标和发现，不建设通用 BI 工具
> - 报告必须包含来源和限制

---

## 1. 目标与产出物

**目标**：把同源指标和 Agent 分析结果交付为经营驾驶舱、Markdown 报告和稳定 Evaluation Card。

最终交付：指标卡、趋势/分组/Top N 图表、异常列表、经营报告、Evidence 面板、Evaluation、运行回放和 Demo。

**明确不做**：图表拖拽设计器、任意数据源连接器、实时流式 BI、PDF 精排、自动发布经营决策。

---

## 2. 关键技术决策

- 图表输入只接受第 41-42 期结构化数据，不从 LLM 文本解析数字。
- 报告固定包含数据范围、质量、指标口径、发现、风险假设和来源。
- Evaluation 检查指标一致、Evidence 覆盖、限制说明和幻觉风险。
- 结论和图表共用同一 `insight_id`，避免页面与报告不一致。

---

## 3. 模块拆分

```text
business/bi/report/      BiReportBuilder
business/bi/evaluation/  BiEvaluationService
frontend/components/bi/  Dashboard、Chart、Insight、Evidence、Evaluation
docs/demo/bi/             演示脚本
```

---

## 4. 实现步骤

### Day 1：驾驶舱骨架

展示报价、订单、交付、产能和 Agent 运行指标。

**验收**：所有指标有口径和时间范围入口。

### Day 2：图表和 Evidence 联动

实现趋势、分组和 Top N 最小图表集。

**验收**：点击图表发现可查看原始统计和业务对象。

### Day 3：报告 Artifact

生成标准 Markdown 经营报告和来源索引。

**验收**：报告数字与驾驶舱完全一致。

### Day 4：Evaluation 与回放

实现评分、风险项和历史分析回放。

**验收**：删除 Evidence 或修改数字会使评测失败。

### Day 5：Bad Case 和 Demo

覆盖脏数据、小样本、口径冲突和工具失败。

**验收**：5 分钟内演示从业务数据到可复核报告。

---

## 5. 测试方案

### 5.1 单元测试

报告一致性、图表映射、Evaluation、来源覆盖和前端失败状态。

### 5.2 手测清单

正常报告、脏数据阻断、Evidence 缺失、历史回放和导出。

**完成标准**：针对性测试全绿 + 手测逐条通过。

---

## 6. 文档联动

- [ ] BI Demo、指标口径和已知限制。
- [ ] 第 47 期面试指标从本期评分卡复用。

---

## 7. 执行细化、失败路径与回滚

### 7.1 方案取舍与门槛

| 决策 | 采用方案 | 放弃方案及原因 |
|------|----------|----------------|
| Dashboard | 固定经营问题驱动的少量视图 | 通用 BI 设计器范围过大 |
| 图表 | 后端指标 + 明确单位/时间窗/筛选 | 前端重算导致口径漂移 |
| 报告 | 结论优先、图表和 Evidence 支撑 | 纯图表堆砌不利于行动 |
| 评估 | 数值准确、结论支持度、质量披露、可行动性 | 只评价文案流畅度无业务意义 |

数值与人工基准按舍入规则完全一致；所有关键结论有指标 Evidence；坏数据必须显示质量警告；报告必须包含时间窗、口径版本和限制。

### 7.2 每日执行清单与测试

- **Day 1 目标**：实现经营总览、报价、交付、产能四类视图及筛选。
- **Day 2 目标**：实现安全图表数据契约、空态、坏数据态和文本摘要。
- **Day 3 目标**：从结构化分析生成 Markdown/JSON 报告 Artifact。
- **Day 4 目标**：构建标准、异常、坏数据、无数据、口径歧义评估集。
- **Day 5 目标**：完成 Dashboard → 追因 → 报告 → Evidence 的演示。

`BiDashboardQueryTest`、`BiReportRendererTest`、`BiEvaluationServiceTest` 各不少于 10 个用例。验收：`mvn test -Dtest=BiDashboardQueryTest,BiReportRendererTest,BiEvaluationServiceTest -DskipTests=false`。

图表失败时保留表格/文本；指标版本异常时回退 active version，历史报告不可被新口径重写。
