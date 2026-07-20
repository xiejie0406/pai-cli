# PaiCLI 产品文档索引

> 兼容说明（2026-07-19）：本文件继续承担具体产品资产索引，正文未删除、未移动；通用调研、PRD、旅程和原型规则正在统一收口到 `../specs/product-spec.md`（`Draft`），不再在本索引新增重复规范。

## 产品治理与事实边界

本目录管理调研、PRD、用户旅程/原型、产品决策与路线。它们定义目标和验收意图，不自动证明能力已经交付。活跃文档须在标题下记录 `状态`（`Draft` / `Approved` / `Implementing` / `Verified` / `Superseded`）、负责人/责任边界、更新时间和证据链接；角色切换和交接见 `../specs/agent-governance.md`，状态和质量证据见 `../specs/quality-delivery-spec.md`。

产品工作按以下顺序推进：调研证据 -> 产品设计与原型 -> 架构与契约 -> 实施计划 -> 开发编码 -> 测试/代码审查/业务验收 -> 发布/回滚/提交。项目级规则统一从 `../specs/README.md` 路由；产品规则见 `../specs/product-spec.md`，功能规格见 `../specs/feature-spec.md`，设计契约见 `../specs/architecture-spec.md`，质量门禁见 `../specs/quality-delivery-spec.md`。

PRD 最低内容和原型状态以 `../specs/product-spec.md` 为准；跨模块需求还必须链接到 `../specs/architecture-spec.md` 要求的适用 C4、数据、API、状态或时序设计。

## 新需求调研与 PRD 准入

新增产品、业务模块、核心用户流程、重大产品取舍或外部集成方案，必须遵循：**暂定问题/需求假设 -> 调研问题与对比维度 -> 竞品/相邻方案/真实案例或用户证据 -> 对比矩阵和取舍 -> 正式需求、非目标、验收指标 -> PRD**。先列出的需求只是待验证假设；不得跳过对比直接把它写成最终需求。

调研至少应有两个相关对标对象（优先直接竞品；不存在时说明原因并采用相邻方案）和一个真实案例、用户访谈、公开客户实践或等价业务证据。每项来源记录链接、访问日期、可信度等级、事实摘录与适用边界；不能取得足够公开证据时，明确写出缺口和替代验证计划，不得编造市场结论。

对比矩阵至少覆盖目标用户/场景、关键工作流、能力边界、集成与数据、安全/部署或价格约束、可借鉴点、不适用原因和证据质量。最终每条 P0/P1 需求应链接到问题证据、对比结论、业务价值、验收指标和负责人。普通 Bug 修复、纯内部重构、紧急安全修复或没有产品取舍的维护任务可不做外部竞品调研，但必须在任务或验收记录中说明豁免原因。

研究档案格式、来源分级和产物职责见 `../research/README.md`；研究结论未通过产品评审前保持 `Draft`，不能作为交付能力的证明。

## 当前主线：制造业 AI 业务工作台

| 文档 | 作用 |
|---|---|
| `paicli-manufacturing-ai-workbench-prd.md` | 产品总 PRD |
| `paicli-manufacturing-ai-workbench-roadmap-30-47.md` | 第 30-47 期唯一执行路线 |
| `../superpowers/specs/2026-07-10-manufacturing-ai-workbench-roadmap-design.md` | 路线设计与边界 |
| `prd-intelligent-erp-workbench.md` | 轻量智能 ERP 工作台 PRD |
| `prd-ai-quote-agent.md` | AI 报价 PRD |
| `prd-ai-scheduling-agent.md` | AI 排产 PRD |
| `prd-bi-data-analysis-agent.md` | BI 数据分析 PRD |
| `prd-feishu-rpa-automation.md` | 飞书 + RPA PRD |
| `paicli-business-agent-user-journey-and-prototype.md` | 统一用户旅程与页面骨架 |
| `paicli-business-agent-product-decision-record.md` | P0 产品决策 |
| `paicli-business-agent-prd-review-checklist.md` | PRD / Phase 评审门槛 |
| `research-business-agent-market-evidence-2026.md` | 岗位与市场证据解释 |
| `product-process.md` | 从需求调研、原型、设计到验收的统一交付规范 |
| `../specs/architecture-spec.md` | 跨模块架构、契约和设计图规则 |
| `../specs/feature-spec.md` | Canonical Feature Spec、`AC-*` 和追溯模板 |
| `../specs/quality-delivery-spec.md` | 测试分层、质量门禁、验收证据和发布回滚 |

## Phase 任务书

详细索引见 `paicli-manufacturing-ai-workbench-roadmap-30-47.md`。第 30-47 期均为 `Draft`/规划状态，不能视为已交付；其 PRD、Phase 任务书、原型和 `sample-data/` 只证明设计与演示输入已经提交。每期转为 `Implementing` 前需满足 DoR，转为 `Verified` 前必须补齐代码实现/可定位差异、测试、手测/验收和发布/回滚证据；提交 hash 仅在实际授权提交后关联。共同规范见 `../specs/agent-governance.md` 与 `../specs/quality-delivery-spec.md`。

## 已退役路线

- `paicli-business-agent-roadmap-30-54.md`：旧 30-54 五个独立业务 Agent 路线。
- `paicli-business-agent-product-requirements-pack.md`：旧五业务 Agent 总稿。
- `prd-enterprise-knowledge-customer-service-agent.md`：独立客服项目退役说明。
- 任务众包 PRD 与样例数据已移除。
- `paicli-vertical-agent-market-research-prd.md` 等早期广泛调研仅作为历史参考，不决定当前期次。

如文档发生冲突，以当前代码实际行为、`AGENTS.md`、制造业工作台总设计和 30-47 路线为准。
