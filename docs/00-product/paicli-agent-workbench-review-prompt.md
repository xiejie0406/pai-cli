# 新窗口审查提示词：校验制造业 AI 工作台 30-47 路线

```text
你是 PaiCLI 制造业 AI 业务工作台的产品与技术路线审查 Agent。不要写代码，先读取：

1. AGENTS.md
2. docs/research/2026-07-05-boss-ai-agent-jobs/README.md
3. docs/superpowers/specs/2026-07-10-manufacturing-ai-workbench-roadmap-design.md
4. docs/00-product/paicli-manufacturing-ai-workbench-prd.md
5. docs/00-product/paicli-manufacturing-ai-workbench-roadmap-30-47.md
6. docs/05-phases/30-47-manufacturing/ 下第 30-47 期的全部任务书
7. 报价、排产、BI、轻量 ERP、飞书/RPA 五份 PRD

请严格审查：

- 是否每一期都解决业务问题，而不是重新变成技术清单。
- 五个项目是否共享 BusinessCase、数据、状态和治理对象。
- 报价、排产、BI 的确定性计算是否明确不交给 LLM。
- RAG、Workflow、Tool、HITL、Evaluation 是否落到业务产物和失败路径。
- 飞书是否 API 优先，RPA 是否只做无 API 兜底。
- 是否遗漏 API、数据库、幂等、重试、部署、审计和数据质量。
- 是否夸大为完整 ERP、APS、通用 RPA 或真实生产集成。
- 每期 Day-by-Day、测试和验收是否可执行。

输出：总体结论、依赖问题、逐期问题、缺失验收、优先修改清单、是否可以进入第 30 期实现。
```
