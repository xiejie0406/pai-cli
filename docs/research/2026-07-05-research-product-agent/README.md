# 研究档案：研究报告 / 产品调研 Agent

## 研究主题

面向产品经理、创业者、研发负责人和小团队的产品调研 Agent。

用户输入一个产品方向后，系统自动完成多源调研、竞品整理、功能矩阵、需求判断、PRD 和 phase 执行文档生成，并把资料沉淀到本地文件夹。

## 本次结论

这个方向值得作为 PaiCLI 第一个垂直领域 Agent 推进。

原因：

- 用户痛点明确：产品方向验证、竞品调研、PRD 编写和研发拆解高度重复，但人工整理耗时。
- PaiCLI 已有基础：联网搜索、本地文件读写、Markdown 交付、Runtime API 和 Web Console 已经具备雏形。
- 和通用 AI 搜索有差异：通用 AI 往往只给答案，PaiCLI 可以把过程、来源和交付物本地化。
- MVP 风险可控：不需要接 CRM、工单或企业内部系统，先用公开资料和本地 Markdown 即可验证。

## 关联文档

- 产品 PRD：`docs/00-product/research-product-agent-product-prd.md`
- 竞品调研与功能矩阵：`docs/00-product/research-product-agent-market-prd.md`
- 垂直 Agent 总方向调研：`docs/00-product/paicli-vertical-agent-market-research-prd.md`
- 第 25 期 phase 文档：`docs/05-phases/25-29-capabilities/phase-25-research-product-agent.md`
- 来源清单：`docs/research/2026-07-05-research-product-agent/sources.md`

## 建议下一步

1. 先确认 PRD 里的 P0 范围。
2. 再确认默认资料库路径是否固定为 `docs/research/`。
3. 然后按 `docs/05-phases/25-29-capabilities/phase-25-research-product-agent.md` 从 Day 1 开始实现。
