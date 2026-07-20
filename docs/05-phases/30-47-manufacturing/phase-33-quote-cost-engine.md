# 第 33 期开发任务：报价数据与确定性成本引擎

> 这份文档是给执行 Agent 的开发任务说明书，自包含、可直接照着推进。
>
> **开工前必读**：
> 1. `AGENTS.md` 与工程手册
> 2. 第 30-32 期文档与报价 PRD
> 3. `sample-data/quote/`
>
> **执行原则**：
> - 金额和毛利只由确定性 Java 代码计算
> - 缺数据时停止报价，不允许 LLM 补数

---

## 1. 目标与产出物

**目标**：从询价、材料、工艺、人工、外协、损耗和管理费生成可追溯成本拆解，为 Agent 报价提供可靠工具。

最终交付：报价领域模型、数据读取器、成本计算器、毛利/建议价计算、`quote-cost-breakdown.json`、错误与缺口清单。

**明确不做**：通用 CPQ、复杂产品配置、自动外发、LLM 算术、真实 ERP/CRM 数据。

---

## 2. 关键技术决策

- 所有输入带 `source_ref`，所有金额明细能反查字段和公式。
- 计算统一使用 `BigDecimal`、明确币种和舍入规则。
- 缺材料价、工艺路线或数量时返回 `needs_more_info`，不生成建议价。
- 计算工具注册到 ToolRegistry，但工具不负责自然语言解释。

---

## 3. 模块拆分

```text
src/main/java/com/paicli/business/quote/
├── model/ QuoteInput、CostBreakdown、QuoteGap
├── data/  QuoteDataLoader
├── calc/  QuoteCostCalculator、MarginCalculator
└── tool/  QuoteCostTool
```

---

## 4. 实现步骤

### Day 1：报价数据模型与读取

定义字段、单位、币种、来源和校验；读取统一样例 Case。

**验收**：`RQ-001` 能解析为完整 `QuoteInput`，非法单位明确失败。

### Day 2：成本计算

实现材料、工艺、人工、外协、损耗和管理费公式。

**验收**：固定输入得到稳定成本，逐项金额之和等于总成本。

### Day 3：毛利和建议价

根据客户类型和规则计算最低价、目标价和毛利。

**验收**：边界毛利、零数量和金额精度用例结果正确。

### Day 4：缺口与 Tool 接入

生成待补信息，注册只读计算工具并输出结构化结果。

**验收**：删除材料价后工具返回缺口，不返回伪造报价。

### Day 5：Artifact 与测试

生成成本 JSON，补公式、舍入、缺失和异常数据测试。

**验收**：Artifact 中每个金额都有公式和 `source_ref`。

---

## 5. 测试方案

### 5.1 单元测试

`QuoteDataLoaderTest`、`QuoteCostCalculatorTest`、`MarginCalculatorTest`、`QuoteCostToolTest`，覆盖正常、缺字段、负数、精度和重复行。

### 5.2 手测清单

1. 运行 `RQ-001` → 生成完整成本拆解。
2. 删除材料价 → 状态变为 `needs_more_info`。

**完成标准**：针对性测试全绿 + 两条手测通过。

---

## 6. 文档联动

- [ ] 报价 PRD 公式、字段、舍入和错误规则。
- [ ] `sample-data/quote/README.md` 或总索引。

---

## 7. 执行细化、失败路径与回滚

### 7.1 方案取舍

| 决策 | 采用方案 | 不采用方案及原因 |
|------|----------|------------------|
| 金额类型 | `BigDecimal` + 明确 scale/rounding | `double` 有累计精度误差；LLM 算术不可复现 |
| 公式组织 | 版本化 Java 规则 + 明细行 | Prompt 中写公式难测试；通用规则 DSL 超出范围 |
| 缺失数据 | 返回 `needs_more_info` + `QuoteGap` | 默认补零或让模型猜测会生成错误报价 |
| Artifact | 结构化 JSON，逐项带 `formula`/`source_ref` | 只输出自然语言无法复算和审计 |

### 7.2 每日执行清单

- **Day 1 目标**：冻结 `QuoteInput`、币种、单位和来源；依次完成字段校验、重复行规则、样例读取和错误定位。
- **Day 2 目标**：分别实现材料、人工、设备、外协、损耗、制造费用；每项先算数量基础，再算金额，最后汇总。
- **Day 3 目标**：实现 `最低价=总成本/(1-最低毛利率)` 等规则；覆盖零数量、100% 毛利、负数和舍入边界。
- **Day 4 目标**：注册只读 `quote_cost_calculate` 工具；schema 禁止额外字段，失败只返回业务错误和缺口清单。
- **Day 5 目标**：生成 Artifact、公式说明和基准快照；确认每一分钱能反查输入和公式版本。

### 7.3 精确测试与验收

- `QuoteDataLoaderTest`：不少于 10 个用例，覆盖单位、币种、重复行、缺字段和来源。
- `QuoteCostCalculatorTest`：不少于 16 个用例，覆盖六类成本、汇总恒等式、精度和异常值。
- `MarginCalculatorTest`：不少于 10 个用例，覆盖最低价/目标价、毛利边界和舍入。
- `QuoteCostToolTest`：不少于 8 个用例，覆盖 schema、缺口、错误脱敏和只读性。

验收命令：`mvn test -Dtest=QuoteDataLoaderTest,QuoteCostCalculatorTest,MarginCalculatorTest,QuoteCostToolTest -DskipTests=false`。

### 7.4 失败与回滚

- 缺价格、数量、工艺路线或币种 → 停止计算，不产生建议价。
- 除零、溢出、负金额或不支持单位 → 返回稳定错误码，不输出部分总价。
- 公式升级必须保留 `formula_version`；新版本异常时切回旧版本，不覆盖既有 Artifact。
- 本期工具仅新增注册项；回滚时移除注册并保留 JSON 产物用于审计。
