# PaiCLI 制造业 AI 业务工作台 30-47 期路线设计

> 状态：已确认，作为第 30-47 期文档重写基线。
>
> 本设计只调整产品路线和开发任务书，不代表相关代码已经交付。

## 1. 背景与问题

Boss 直聘 100 个应用层 AI Agent 岗位样本显示，企业关心的是后端交付、业务系统集成、RAG、Workflow、工具调用、评测、部署和稳定性。旧 30-47 路线把这些内容拆成独立技术期，业务价值出现太晚；后续 30-54 路线又把方向扩成五个互相独立的业务 Agent，造成范围过大和重复建设。

本次重排采用一个原则：

```text
业务项目驱动，技术能力按需实现；
每个技术点必须落到业务输入、Workflow、Artifact、HITL 或 Evaluation 上。
```

## 2. 产品定位

产品统一命名为 **PaiCLI 制造业 AI 业务工作台**。

它不是完整 ERP、MES 或 APS，而是在 PaiCLI Agent 底座上实现的轻量制造业务工作台，用统一数据链串联五个项目包：

1. 轻量智能 ERP 工作台。
2. AI 报价 Agent。
3. AI 排产 Agent。
4. BI 数据分析 Agent。
5. 飞书 + RPA 业务自动化。

统一业务链：

```text
询价 -> 报价 -> 人工审批 -> 订单 -> 排产 -> 执行数据 -> BI 分析
  ^                                                        |
  +----------- 飞书入口 / 通知 / 审批 + RPA 回填 ---------+
```

## 3. 关键产品决策

### 3.1 智能 ERP 是容器，不是完整 ERP

P0 只管理 `CustomerRequest`、`Quote`、`Order`、`ProductionPlan`、`MetricSnapshot` 和 Agent 运行治理对象。采购、财务、WMS、真实 MES、多租户和复杂 RBAC 不在范围内。

### 3.2 三个业务 Agent 共用一套数据

报价审批通过后形成订单；排产消费订单；BI 消费报价、订单和排产结果。禁止为三个项目各造一套孤立 mock 数据和状态模型。

### 3.3 确定性计算不交给 LLM

成本、毛利、产能、库存、日期和指标由 Java 代码计算。LLM 负责自然语言解析、工具选择、证据归纳、风险解释和报告草稿。

### 3.4 飞书优先 API，RPA 只做无 API 兜底

飞书通过 OpenAPI / SDK 接入多维表格、机器人、文档、审批和事件；浏览器自动化只处理 Mock Legacy ERP 等没有标准 API 的页面，不建设通用 RPA 引擎。

### 3.5 治理能力嵌入业务

`RunEvent`、Tool Trace、Artifact、Evidence、HITL、Evaluation、Audit 不再独立成产品，而是五个项目共享的运行与治理能力。

## 4. 期次结构

| 期次 | 项目包 | 目标 |
|---:|---|---|
| 30-32 | 轻量智能 ERP | 建立统一业务对象、数据服务和工作台 MVP |
| 33-36 | AI 报价 | 完成成本、证据、风险、审批和 Demo 闭环 |
| 37-40 | AI 排产 | 完成约束、启发式排产、风险和 Demo 闭环 |
| 41-43 | BI | 完成数据质量、指标语义、分析和驾驶舱 |
| 44-46 | 飞书 + RPA | 完成真实协作入口、审批通知和旧系统自动化 |
| 47 | 总集成 | 端到端验收、部署、文档和面试作品集 |

## 5. 统一数据与治理对象

```text
BusinessCase
├── CustomerRequest
├── Quote
├── Order
├── ProductionPlan
├── MetricSnapshot
├── WorkflowRun / WorkflowStep
├── Artifact
├── Evidence
├── RiskItem
├── ReviewItem
└── EvaluationCard
```

统一状态：

```text
draft -> data_ready -> running -> artifact_generated
      -> review_required -> approved / rejected / needs_more_info
      -> archived
```

业务对象可以扩展状态，但必须映射回统一状态，方便 Workbench 总览、运行回放和统计。

## 6. 从主线删除或降级的内容

- 删除任务众包与智能验收方向。
- 企业知识库客服不再是独立项目；知识源、RAG、Evidence 融入报价规则、工艺 SOP、指标字典和飞书文档。
- 不做通用 Agent Pack 市场、Prompt 管理平台、Tool Catalog 产品和拖拽式 Workflow 编辑器。
- 不做通用 RPA 引擎、多租户 SaaS、桌面壳、多智能体可视化和完整 ERP/MES/APS。
- 旧 `30-54` 路线只保留退役说明，不再作为执行依据。

## 7. Phase 文档统一验收模板

每一期必须回答：

1. 解决哪个业务问题、服务哪个用户。
2. 使用哪些输入数据和确定性规则。
3. Agent、普通 Java 代码、外部系统分别负责什么。
4. 输出什么 Artifact，依据如何追溯。
5. 哪些失败分支需要停止、重试或人工确认。
6. Evaluation 指标如何计算。
7. 用哪个固定样例验收，成功和失败预期是什么。

## 8. 兼容性与风险

- 第 30-47 期均为待开发规划，不能写入“已交付”清单。
- 现有 CLI、Runtime API、RAG、MCP、HITL 和浏览器能力继续作为底座，不因业务工作台重写。
- 飞书真实接入依赖测试企业、自建应用、权限和凭证；代码与测试必须提供 Mock transport，真实集成作为条件手测。
- 排产仅承诺可解释启发式结果，不承诺最优解。
- 所有样例默认使用脱敏 mock 数据，真实企业系统写操作必须通过 HITL、审计和明确配置。

