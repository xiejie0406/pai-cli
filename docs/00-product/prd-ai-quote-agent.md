# PRD：AI 报价 Agent

> 面向制造业 / 定制品 / B2B 销售场景，从客户询价需求生成成本拆解、建议报价、风险提示和可审批报价单。
>
> P0 产品决策、阈值和不做范围见 `docs/00-product/paicli-business-agent-product-decision-record.md`。

---

## 1. 市场与需求背景

AI 报价属于 CPQ（Configure, Price, Quote）和 RFQ（Request for Quote）自动化方向。市场资料显示，企业正在用 AI 缩短报价周期、减少手工错误、保护毛利，并把报价审批流程结构化。制造业 RFQ 自动化资料也强调：报价流程的关键不是“生成一段话”，而是把散落在邮件、表格、历史报价、工艺规则里的信息结构化，形成可追溯、可审批的报价结果。

2026 年 CPQ 市场资料进一步说明：CPQ 的价值不是“帮销售写一句报价回复”，而是把销售意图转成准确、经过规则校验、可审批、可交付的报价，重点解决 manual quoting errors、discount leakage、margin surprise 和 approval-gated quote。对 PaiCLI 来说，AI 报价 Agent 必须围绕“询价 -> 成本 -> 毛利 -> 风险 -> 审批 -> 报价单”设计，而不是围绕“智能聊天回复”设计。

对 PaiCLI 的意义：

- 有真实业务闭环：询价 -> 成本 -> 报价 -> 审批。
- 可以用本地 mock 数据完成 Demo，不依赖真实 ERP。
- 能展示 RAG、表格读取、规则计算、Workflow、Artifact、HITL、Evaluation。
- 作为制造业 AI 业务工作台的第一个核心业务 Agent，为后续订单、排产和 BI 提供同源数据。

参考：

- DealHub：AI in CPQ 用于更快报价、智能定价和预测洞察。
- Spiral Scout：AI RFQ automation 可从制造业询价资料中提取规格、映射流程、提升决策效率。
- Salesforce：CPQ 软件用于自动计算、报价生成、折扣和审批管理。
- EverWorker：AI quote generation agent 应覆盖输入收集、定价规则、审批和记录更新。
- Digital Applied CPQ 2026：CPQ 用于减少手工报价错误、折扣泄漏和审批断点。
- Databricks 2026 State of AI Agents：企业 Agent 生产化需要 evaluation 和 governance，报价场景必须保留评测和审批。

---

## 2. 产品定位

一句话：

```text
AI 报价 Agent 是一个面向制造业和 B2B 销售的报价助手，能根据客户需求、材料价格、工艺路线和历史报价生成可审批报价单。
```

不是做什么：

- 不接真实公司 ERP / CRM。
- 不使用真实客户、价格、成本、毛利数据。
- 不承诺自动对外发报价。
- 不替代报价工程师最终决策。

要做什么：

- 解析客户询价需求。
- 匹配材料、工艺、历史报价和报价规则。
- 生成成本拆解和建议报价。
- 标记风险和缺失信息。
- 生成报价单 Artifact。
- 高风险报价进入人工审批。

---

## 3. 目标用户

| 用户 | 核心需求 |
|---|---|
| 销售 | 快速形成报价建议和客户版报价说明 |
| 报价工程师 | 检查材料、工艺、人工、损耗、外协是否完整 |
| 销售主管 | 审核毛利、折扣、风险和报价合理性 |
| 经营管理者 | 统计报价效率、报价风险、毛利分布 |
| 面试官 | 看到真实业务闭环和 Agent 工程能力 |

---

## 4. 样例数据

第一版只使用脱敏 mock 数据。

```text
sample-data/quote/
├── customer_requests.csv      客户询价需求
├── material_prices.csv        材料价格
├── process_routes.csv         工艺路线和标准工时
├── historical_quotes.csv      历史报价案例
├── pricing_rules.md           报价规则
└── quote_policy.md            毛利、折扣、审批规则
```

核心字段建议：

| 文件 | 关键字段 |
|---|---|
| `customer_requests.csv` | request_id, customer_type, product_name, material, qty, due_date, tolerance, notes |
| `material_prices.csv` | material, unit_price, unit, updated_at |
| `process_routes.csv` | product_type, process_step, machine_type, standard_hours, labor_rate |
| `historical_quotes.csv` | quote_id, product_name, qty, cost, price, margin, won_lost |
| `pricing_rules.md` | 损耗率、管理费率、目标毛利、折扣规则 |

---

## 5. 业务流程

```text
1. 用户从制造业工作台或飞书入口打开询价 BusinessCase
2. 系统读取同一 case_id 下的客户询价需求
3. Agent 解析产品、材料、数量、交期、特殊要求
4. Agent 读取材料价格和工艺路线
5. Agent 检索相似历史报价
6. Agent 计算成本拆解和建议报价
7. Agent 检查低毛利、缺参数、交期风险、历史差异
8. Agent 生成报价单和风险说明
9. 高风险报价进入人工审批
10. 审批通过后生成客户版报价 Artifact，并可按演示规则创建下游订单
```

---

## 6. 功能范围

### P0：报价闭环 MVP

- 询价需求读取。
- 材料和工艺成本计算。
- 历史报价相似案例检索。
- 成本拆解 JSON。
- 建议报价和毛利率。
- 风险检查。
- 报价单 Markdown。
- 人工审批状态。
- 审批后生成与报价关联的订单候选，供排产和 BI 使用。

### P1：增强能力

- RFQ 文档解析。
- 报价版本对比。
- 客户等级折扣规则。
- 报价失败 / 丢单原因沉淀。
- 报价成功率和毛利 BI。

### P2：后续商业化

- 接 CRM / ERP / MES。
- 多人审批。
- 报价单 PDF。
- 客户邮件草稿。
- 多租户权限和生产级审计平台。

---

## 7. Agent Workflow

| 步骤 | 输入 | Agent 动作 | 输出 |
|---|---|---|---|
| 需求解析 | 客户询价记录 | 提取产品、数量、材料、交期、特殊要求 | `quote-request-summary.json` |
| 规则检索 | 报价规则、历史报价 | 找相似报价和适用规则 | evidence / citations |
| 成本计算 | 材料、工艺、人工、损耗 | 计算成本明细 | `quote-cost-breakdown.json` |
| 风险检查 | 成本、报价、政策 | 检查低毛利、缺信息、交期风险 | `quote-risk-check.md` |
| 报价生成 | 成本和风险 | 生成建议报价和报价单 | `quote-sheet.md` |
| 审批 | 报价单 | 低毛利 / 高金额触发人工审批 | approval event |

---

## 8. 交付物

```text
docs/artifacts/quote/
├── quote-request-summary.json
├── quote-cost-breakdown.json
├── quote-risk-check.md
├── quote-proposal.md
└── quote-sheet.md
```

报价单必须包含：

- 客户需求摘要。
- 成本拆解。
- 建议报价。
- 毛利率。
- 报价依据。
- 风险提示。
- 审批状态。

---

## 9. 关键验收标准

| 验收项 | 标准 |
|---|---|
| 需求解析 | 能识别产品、数量、交期、材料、特殊要求 |
| 成本计算 | 至少包含材料、工艺、人工、损耗、管理费 |
| 历史引用 | 相似历史报价要能显示来源 |
| 报价建议 | 输出建议价、最低价、目标毛利 |
| 风险提示 | 缺参数、低毛利、历史差异大时必须提示 |
| 人工审批 | 低毛利或高金额报价必须进入审批 |
| Artifact | 生成可预览报价单 |
| 不编造 | 数据缺失时必须说明，不得补假价格 |

---

## 10. 评测指标

| 指标 | 说明 |
|---|---|
| costCompleteness | 成本项完整度 |
| marginPass | 毛利是否达到规则要求 |
| evidenceCoverage | 报价依据是否有来源 |
| riskDetected | 是否识别关键风险 |
| approvalRequired | 是否正确触发审批 |
| artifactComplete | 报价单结构是否完整 |

---

## 11. 页面需求

| 区域 | 内容 |
|---|---|
| 左侧 | 报价任务列表、样例数据、报价规则 |
| 中间 | 客户需求、Agent 运行过程、报价摘要 |
| 右侧 | 成本拆解、历史依据、风险、审批 |
| Artifact | 报价单、成本 JSON、风险检查 |

---

## 12. 合规与安全边界

- 不使用真实公司成本、客户、报价数据。
- 不自动发送报价给客户。
- 高风险报价必须人工确认。
- 报价结果只作为建议，不作为最终商业承诺。
- 所有样例数据必须脱敏或虚构。

---

## 13. 用户故事

| 编号 | 角色 | 用户故事 | 价值 | 验收 |
|---|---|---|---|---|
| Q-US-01 | 销售 | 作为销售，我希望输入客户询价后快速得到报价建议 | 先给客户一个有依据的响应 | 生成建议价、最低价、报价有效期 |
| Q-US-02 | 报价工程师 | 作为报价工程师，我希望看到材料、工艺、人工、损耗、外协拆解 | 避免漏算成本 | 成本项完整，缺失项标红 |
| Q-US-03 | 销售主管 | 作为主管，我希望低毛利或高金额报价自动进入审批 | 控制利润和风险 | 触发审批原因清晰 |
| Q-US-04 | 经营管理者 | 作为管理者，我希望后续能统计报价成功率和毛利分布 | 优化报价策略 | 产物保留结构化字段 |
| Q-US-05 | 面试官 | 作为面试官，我希望看到一个真实业务闭环 | 判断候选人是否懂 AI 应用工程 | 能 5 分钟讲清输入、流程、输出、评测 |

---

## 14. 产品稿

### 14.1 页面信息架构

```text
AI 报价 Agent
├── 顶部：场景名称 / 当前报价状态 / 导出按钮 / 人工审批按钮
├── 左侧：询价任务列表
│   ├── 待报价
│   ├── 待补充资料
│   ├── 待主管审批
│   └── 已生成报价单
├── 中间：报价工作区
│   ├── 客户需求摘要
│   ├── Agent 运行步骤 Timeline
│   ├── 报价建议摘要
│   └── 报价单预览
└── 右侧：证据与风险面板
    ├── 成本拆解
    ├── 历史相似报价
    ├── 报价规则命中
    ├── 风险提示
    └── 审批意见
```

### 14.2 核心页面草图

```text
┌────────────────────────────────────────────────────────────────────┐
│ AI 报价 Agent        状态：待主管审批        [导出报价单] [提交审批] │
├───────────────┬──────────────────────────────────────┬─────────────┤
│ 询价任务       │ 客户需求摘要                          │ 成本拆解     │
│ RQ-001 ●待审   │ 产品：aluminum_control_panel           │ 材料  xxx    │
│ RQ-002 待报价  │ 材料：AL6061 数量：120                 │ 工艺  xxx    │
│ RQ-003 缺资料  │ 交期：2026-08-05 公差：+/-0.10mm      │ 损耗  xxx    │
│               │                                      │ 管理费 xxx   │
│               │ Agent Timeline                         │             │
│               │ 1 解析需求 ✓                           │ 历史依据     │
│               │ 2 读取材料价 ✓                         │ Q-2026-011   │
│               │ 3 匹配工艺路线 ✓                       │ Q-2026-018   │
│               │ 4 计算成本 ✓                           │             │
│               │ 5 风险检查 ⚠                           │ 风险         │
│               │                                      │ 低毛利/高额  │
│               │ 报价单预览                             │             │
│               │ 建议单价 / 总价 / 毛利 / 有效期         │ 审批意见     │
└───────────────┴──────────────────────────────────────┴─────────────┘
```

### 14.3 状态流转

```text
新询价
-> 需求已解析
-> 成本已计算
-> 风险已检查
-> 可出报价 / 待补充资料 / 待主管审批
-> 报价单已生成
-> 已确认 / 已驳回 / 已作废
```

### 14.4 空状态与异常状态

| 状态 | 页面文案 | 操作 |
|---|---|---|
| 无询价 | 选择一个样例询价或导入询价表 | 导入 / 使用样例 |
| 缺材料价 | 当前材料没有价格，不能生成可信报价 | 标记缺失 / 进入人工补充 |
| 缺工艺路线 | 当前产品类型没有工艺路线 | 补充工艺 / 暂停报价 |
| 低毛利 | 建议价低于目标毛利 | 提交审批 / 调整价格 |
| 历史差异大 | 与历史报价差异超过阈值 | 查看历史依据 / 人工确认 |

---

## 15. MVP 验收用例

| 用例 | 输入 | 预期输出 |
|---|---|---|
| 正常报价 | `RQ-001` + 完整材料价和工艺路线 | 生成成本拆解、建议报价、报价单 |
| 缺材料价格 | 询价材料不存在于 `material_prices.csv` | 不得编造价格，输出缺失风险 |
| 低毛利 | 建议价低于目标毛利规则 | 触发人工审批 |
| 高金额 | 总价超过审批阈值 | 触发主管审批 |
| 历史差异 | 历史相似报价差异超过 15% | 显示历史报价并提示风险 |
| 交期紧张 | 交期小于规则阈值 | 标记交期风险 |

---

## 16. 第 33-36 期映射

| 期次 | 内容 |
|---:|---|
| 33 | 报价数据、确定性成本和毛利引擎 |
| 34 | 报价 Workflow、规则/历史 Evidence 和待补信息 |
| 35 | 风险、人工审批、内部/客户报价 Artifact |
| 36 | 报价工作台、Evaluation、Bad Case 和 Demo |

---

## 17. 数据字典

### 17.1 QuoteRequest

| 字段 | 类型 | 必填 | 说明 | 示例 |
|---|---|---|---|---|
| request_id | string | 是 | 询价编号 | RQ-001 |
| customer_type | enum | 是 | 客户类型：key_account / standard / new_customer | key_account |
| product_name | string | 是 | 产品名称 | aluminum_control_panel |
| product_type | enum | 是 | 产品类型，用于匹配工艺路线 | sheet_metal |
| material | string | 是 | 主材料 | AL6061 |
| qty | number | 是 | 数量 | 120 |
| due_date | date | 是 | 期望交期 | 2026-08-05 |
| tolerance | string | 否 | 公差要求 | +/-0.10mm |
| notes | string | 否 | 特殊说明 | surface anodized black |

### 17.2 QuoteResult

| 字段 | 类型 | 说明 |
|---|---|---|
| materialCost | number | 材料成本 |
| processCost | number | 工艺 / 人工成本 |
| outsourcingCost | number | 外协成本 |
| wasteCost | number | 损耗成本 |
| managementFee | number | 管理费 |
| totalCost | number | 总成本 |
| suggestedPrice | number | 建议报价 |
| minAcceptablePrice | number | 最低可接受价 |
| targetMargin | number | 目标毛利率 |
| approvalRequired | boolean | 是否需要人工审批 |
| riskItems | array | 风险项列表 |

---

## 18. 产品埋点与评测口径

| 指标 | 埋点 / 计算 | 产品意义 |
|---|---|---|
| quoteGeneratedCount | 成功生成报价单次数 | 判断核心功能使用量 |
| quoteCycleTime | 从选择询价到生成报价单耗时 | 衡量提效价值 |
| missingDataRate | 缺材料价 / 缺工艺路线次数 ÷ 报价次数 | 判断样例数据和业务数据完整度 |
| approvalTriggerRate | 触发审批次数 ÷ 报价次数 | 判断规则是否过松或过严 |
| marginViolationCount | 低于目标毛利报价次数 | 反映报价风险 |
| artifactExportCount | 报价单导出次数 | 判断产物是否真的被使用 |

---

## 19. 竞品 / 对标启发

| 对标方向 | 可借鉴点 | PaiCLI 不照搬的点 |
|---|---|---|
| 传统 CPQ | 规则定价、折扣审批、报价单生成 | 不做完整 CRM / ERP 集成 |
| AI RFQ 自动化 | 从询价资料提取规格和需求 | P0 不做复杂 PDF / CAD 解析 |
| RevOps 报价流程 | 毛利、折扣、审批链路 | 不做真实多人审批 |
| 制造业报价 Excel | 成本拆解清楚、公式透明 | 不继续停留在 Excel 手工流程 |

---

## 20. 产品评审问题

进入开发前，必须确认：

- 报价规则是否足够支撑样例数据，不会让 Agent 编造价格。
- 毛利率、管理费、损耗率是否写成明确规则。
- 哪些风险必须阻断报价，哪些只是提示。
- 报价单是客户版还是内部版，是否要区分展示字段。
- P0 是否只做 mock 数据，不接真实 ERP / CRM。
