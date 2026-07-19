# 旧 30-54 业务 Agent 路线退役说明

> 状态：**已退役，不再作为开发或验收依据。**

原路线计划用 30-54 期分别建设 AI 报价、AI 排产、BI、企业知识库客服、任务众包验收。评审后确认它存在三个问题：

- 五个应用彼此割裂，重复建设 Workflow、Artifact、HITL 和 Evaluation。
- 任务众包与岗位调研关联弱且合规成本高。
- 技术模块虽然被放进业务，但缺少一条共享的数据链和真实系统集成。

新路线收敛为第 30-47 期 **PaiCLI 制造业 AI 业务工作台**：轻量智能 ERP 作为统一容器，报价、排产、BI 共享业务数据，飞书 + RPA 负责外部系统集成。

唯一有效路线：

- `docs/00-product/paicli-manufacturing-ai-workbench-roadmap-30-47.md`
- `docs/superpowers/specs/2026-07-10-manufacturing-ai-workbench-roadmap-design.md`

原 30-54 期次、任务众包项目和“五个互相独立业务 Agent”的拆法全部停止使用。

