# PaiCLI 制造业 AI 业务工作台 30-47 期路线图

> 本文是第 30-47 期唯一执行路线。详细决策见 `docs/superpowers/specs/2026-07-10-manufacturing-ai-workbench-roadmap-design.md`。
>
> 路线状态：已规划、未实现。每一期开始前以 `docs/05-phases/30-47-manufacturing/` 下对应阶段文档为任务书。

## 1. 总目标

第 30-47 期不再按孤立技术点推进，而是完成一套制造业 AI 业务工作台：

```text
询价 -> AI 报价 -> 审批 -> 订单 -> AI 排产 -> 执行数据 -> BI 分析
                      + 飞书业务入口、通知、审批与 RPA 旧系统回填
```

五个项目包共享 PaiCLI 的 ReAct、ToolRegistry、RAG、MCP、HITL、Runtime API 和浏览器能力。技术点只有在产生业务价值时才进入任务书。

## 2. 30-47 总览

| 期次 | 项目 | 标题 | 主要业务产物 |
|---:|---|---|---|
| 30 | 轻量智能 ERP | 产品边界、业务链与样例数据 | 总 PRD、领域字典、统一样例链 |
| 31 | 轻量智能 ERP | BusinessCase 数据服务 | SQLite 数据、状态流、业务 API |
| 32 | 轻量智能 ERP | 制造业 AI 工作台 MVP | Case 总览、运行轨迹、风险、产物、复核 |
| 33 | AI 报价 | 报价数据与确定性成本引擎 | 成本拆解 JSON |
| 34 | AI 报价 | 报价 Workflow 与证据 | 报价建议、Evidence、待补信息 |
| 35 | AI 报价 | 风险、审批与报价 Artifact | 内部报价单、客户草稿、审批卡 |
| 36 | AI 报价 | 报价工作台与评测 Demo | 报价页面、评分卡、Bad Case |
| 37 | AI 排产 | 订单、工艺、设备与库存约束 | 排产领域模型、约束检查 |
| 38 | AI 排产 | 可解释启发式排产引擎 | 排产表、负载和延期结果 |
| 39 | AI 排产 | 插单、缺料与风险 Workflow | 插单影响、瓶颈和风险报告 |
| 40 | AI 排产 | 排产工作台与评测 Demo | 排产页面、Gantt 数据、人工确认 |
| 41 | BI | 数据质量与指标语义层 | 数据画像、指标快照 |
| 42 | BI | 多步骤经营分析 Agent | 趋势、分组、Top N、异常 Evidence |
| 43 | BI | 经营驾驶舱与报告评测 | BI 页面、经营报告、评分卡 |
| 44 | 飞书 + RPA | 飞书 Connector 与业务入口 | 多维表格、消息事件、状态写回 |
| 45 | 飞书 + RPA | 飞书审批、文档与通知闭环 | 审批、飞书文档、业务通知 |
| 46 | 飞书 + RPA | Legacy ERP 浏览器自动化 | 订单抓取、结果回填、异常恢复 |
| 47 | 总集成 | 端到端验收、部署与作品集 | 集成 Demo、手测、架构图、面试稿 |

## 3. 依赖顺序

```text
30 -> 31 -> 32
             -> 33 -> 34 -> 35 -> 36
             -> 37 -> 38 -> 39 -> 40
             -> 41 -> 42 -> 43
             -> 44 -> 45 -> 46
                               -> 47
```

- 第 31-32 期提供五个项目共用的数据与 Workbench。
- 报价审批通过后生成订单，供排产使用。
- BI 必须消费报价、订单和排产的同源数据。
- 飞书/RPA 在已有业务闭环上完成真实系统集成，不另造业务 Demo。

## 4. 技术能力归属

| 技术能力 | 落地项目 |
|---|---|
| Runtime Event / Tool Trace / Artifact | 第 32 期统一工作台，并被后续项目复用 |
| Prompt / RAG / Evidence | 第 34 期报价依据、第 42 期 BI 结论、第 45 期飞书文档 |
| Workflow / State / Recovery | 报价、排产和 RPA 的业务状态流 |
| HITL / Audit | 报价审批、排产确认、飞书/RPA 外部写入 |
| Evaluation / Replay | 第 36、40、43 期各自业务评分，第 47 期总验收 |
| MCP / API Adapter | 第 44-46 期飞书和 Legacy ERP 集成 |
| 部署与稳定性 | 各期失败分支，第 47 期统一交付 |

## 5. 总体验收标准

完成第 47 期时必须满足：

- 同一条样例询价能形成报价、订单、排产和 BI 指标。
- 金额、产能、日期和指标由确定性代码计算，不依赖 LLM 算术。
- 关键结论能追溯到数据字段、规则或 Evidence。
- 报价审批、排产发布、飞书/RPA 写操作存在人工确认和审计。
- 成功、缺数据、低毛利、缺料、延期、外部 API 失败等路径均可复现。
- 飞书无真实凭证时可用 Mock transport 完成自动化测试；有测试企业时可手工验收真实链路。
- README、架构图、手测清单和面试讲稿不夸大未实现能力。

## 6. 明确不做

- 完整 ERP、MES、APS、WMS、CRM 和财务系统。
- 任务众包与智能验收平台。
- 独立企业知识库客服产品。
- 通用 RPA 平台、流程画布、Agent/Prompt/Tool 市场。
- 多租户 SaaS、复杂 RBAC、真实支付和自动业务决策。

## 7. 详细任务书索引

| 期次 | 文档 |
|---:|---|
| 30 | `docs/05-phases/30-47-manufacturing/phase-30-manufacturing-ai-workbench-product.md` |
| 31 | `docs/05-phases/30-47-manufacturing/phase-31-business-case-data-service.md` |
| 32 | `docs/05-phases/30-47-manufacturing/phase-32-manufacturing-ai-workbench-mvp.md` |
| 33 | `docs/05-phases/30-47-manufacturing/phase-33-quote-cost-engine.md` |
| 34 | `docs/05-phases/30-47-manufacturing/phase-34-quote-agent-workflow-evidence.md` |
| 35 | `docs/05-phases/30-47-manufacturing/phase-35-quote-risk-approval-artifacts.md` |
| 36 | `docs/05-phases/30-47-manufacturing/phase-36-quote-workbench-evaluation-demo.md` |
| 37 | `docs/05-phases/30-47-manufacturing/phase-37-scheduling-domain-constraints.md` |
| 38 | `docs/05-phases/30-47-manufacturing/phase-38-explainable-scheduling-engine.md` |
| 39 | `docs/05-phases/30-47-manufacturing/phase-39-scheduling-risk-workflow.md` |
| 40 | `docs/05-phases/30-47-manufacturing/phase-40-scheduling-workbench-evaluation-demo.md` |
| 41 | `docs/05-phases/30-47-manufacturing/phase-41-bi-data-quality-semantic-layer.md` |
| 42 | `docs/05-phases/30-47-manufacturing/phase-42-bi-agentic-analysis.md` |
| 43 | `docs/05-phases/30-47-manufacturing/phase-43-bi-dashboard-report-evaluation.md` |
| 44 | `docs/05-phases/30-47-manufacturing/phase-44-feishu-connector-business-entry.md` |
| 45 | `docs/05-phases/30-47-manufacturing/phase-45-feishu-approval-doc-notification.md` |
| 46 | `docs/05-phases/30-47-manufacturing/phase-46-rpa-legacy-erp-automation.md` |
| 47 | `docs/05-phases/30-47-manufacturing/phase-47-integrated-demo-docs-portfolio.md` |

## 8. 阶段门与停止条件

| 阶段门 | 必须通过 | 未通过时处理 |
|--------|----------|--------------|
| G0 产品基线（30） | 术语、Golden Case、非目标、18 期映射一致 | 不进入代码实现，先修正文档和样例 |
| G1 业务底座（31-32） | Case 状态合法、API 幂等、事件可恢复、Artifact 安全 | 后续项目不得各建自己的存储/工作台 |
| G2 AI 报价（33-36） | 金额可复算、缺数据停止、高风险审批、8 个评估 Case | 不生成订单，不标记报价项目交付 |
| G3 AI 排产（37-40） | 硬约束违规为 0、结果确定、风险可解释、发布需确认 | 不发布计划，不宣称 APS/最优排产 |
| G4 BI（41-43） | 指标口径唯一、质量门禁有效、结论带 Evidence | 不输出正式报告，不展示误导图表 |
| G5 飞书/RPA（44-46） | Mock 全绿、幂等、失败可恢复、写入有审批和回读 | 关闭外部写入，保留本地/人工流程 |
| G6 总验收（47） | Golden/Bad Case、文档、手测和作品集一致 | README/ROADMAP 不得更新为已交付 |

## 9. 跨期稳定契约

- `case_id` 是五项目唯一业务关联主键；业务对象使用各自 ID，不互相冒充。
- 金额、日期、产能和指标只由版本化确定性代码生成；Agent 只负责组织、解释和建议。
- 所有 Workflow 使用第 32 期事件契约；后续项目只增加业务 step 类型，不新建事件总线。
- Artifact、Evidence、RiskItem、ReviewItem、EvaluationCard 复用统一结构和工作台面板。
- 高风险动作先经过策略层，再进入 HITL；业务审批不能覆盖安全策略拒绝。
- 飞书和 RPA 都通过 adapter/mock 隔离，核心测试不依赖真实账号和网络。

## 10. 每期完成定义（Definition of Done）

每一期只有同时满足以下条件才能在 `ROADMAP.md` 标为完成：

1. 任务书规定的业务输入、正常产物和主要失败产物均已实现。
2. 指定单元测试已编写；涉及外部系统的核心路径可用 mock/fake 验证。
3. 涉及 TUI、网页、浏览器或外部交互的手测清单逐条执行并记录真实结果。
4. `AGENTS.md`、`README.md`、`ROADMAP.md` 和对应 PRD 按实际行为同步，没有把规划写成现状。
5. 兼容性、数据迁移、安全和回滚路径明确；不存在未说明的高风险自动写入。
6. Artifact/Evidence/审计足以让另一名开发者复核结果，而不是只看演示口述。

## 11. 关键里程碑 Demo

- **M1（32 期）**：打开 `RQ-001`，展示 Case、运行时间线、产物、证据、风险和审批骨架。
- **M2（36 期）**：从询价生成可复算报价，演示缺数据和低毛利审批。
- **M3（40 期）**：从订单生成无硬约束违规初排，演示设备故障/插单重排和人工确认。
- **M4（43 期）**：从同源事实生成经营指标、异常追因和带 Evidence 报告。
- **M5（46 期）**：飞书输入/审批/通知与受控 legacy ERP 写回；外部失败可恢复。
- **M6（47 期）**：15 分钟端到端业务 Demo + 5 分钟架构/取舍/限制说明。
