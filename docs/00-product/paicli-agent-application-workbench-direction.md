# PaiCLI 后续产品方向：制造业 AI 业务工作台

> 本文记录方向结论。详细产品与期次以制造业工作台 PRD、设计和 30-47 路线为准。

## 1. 方向结论

岗位调研证明企业需要应用工程、业务系统集成、RAG、Workflow、Tool Calling、评测和部署，但这些能力不应继续拆成孤立技术项目。

PaiCLI 后续定位：

```text
Java Agent CLI 底座
-> 制造业 AI 业务工作台
-> 报价、排产、BI 业务闭环
-> 飞书 API 与 RPA 系统集成
```

## 2. 为什么选择制造业业务链

- 报价和排产来自明确的实际业务经验，规则、输入和产物可验证。
- BI 消费前两个项目真实产生的数据，避免“上传 CSV 让模型总结”。
- 飞书/RPA 对应岗位中的系统集成和流程自动化要求。
- 轻量 ERP 只提供统一 Case、状态和数据，不扩成传统 ERP 开发。

## 3. 技术能力如何落地

| 技术 | 业务价值 |
|---|---|
| RAG / Evidence | 报价规则、工艺 SOP、指标口径可追溯 |
| Workflow | 报价、排产、BI 和外部写回有稳定步骤与失败分支 |
| Tool / MCP | 确定性计算和飞书/旧系统连接 |
| HITL / Audit | 报价、计划和外部写入可控 |
| Evaluation / Replay | 证明结果可靠并能定位 Bad Case |
| Runtime API / Workbench | 把 CLI 底座交付为可运行业务应用 |

## 4. 当前主线

- 总设计：`docs/superpowers/specs/2026-07-10-manufacturing-ai-workbench-roadmap-design.md`
- 总 PRD：`docs/00-product/paicli-manufacturing-ai-workbench-prd.md`
- 路线：`docs/00-product/paicli-manufacturing-ai-workbench-roadmap-30-47.md`

旧 30-47 技术堆叠路线和 30-54 五个独立业务 Agent 路线均已退役。

